const { DatabaseSync } = require('node:sqlite');
const path = require('path');
const fs = require('fs');

const dbPath = process.env.DB_PATH || path.join(__dirname, 'production_monitoring.db');
const db = new DatabaseSync(dbPath);
db.exec('PRAGMA foreign_keys = ON');

function initDb() {
  db.exec(`
    CREATE TABLE IF NOT EXISTS users (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      username TEXT NOT NULL UNIQUE,
      display_name TEXT NOT NULL,
      password_hash TEXT NOT NULL,
      role TEXT NOT NULL CHECK(role IN ('ADMIN','OPERATOR','LEADER','TECHNICIAN','SUPERVISOR')),
      is_active INTEGER NOT NULL DEFAULT 1,
      created_at TEXT NOT NULL DEFAULT (datetime('now'))
    );

    CREATE TABLE IF NOT EXISTS production_lines (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      line_code TEXT NOT NULL UNIQUE,
      line_name TEXT NOT NULL,
      description TEXT,
      daily_target INTEGER NOT NULL DEFAULT 1000,
      is_active INTEGER NOT NULL DEFAULT 1
    );

    CREATE TABLE IF NOT EXISTS machines (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      line_id INTEGER NOT NULL,
      machine_code TEXT NOT NULL UNIQUE,
      machine_name TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'RUNNING',
      FOREIGN KEY (line_id) REFERENCES production_lines (id)
    );

    CREATE TABLE IF NOT EXISTS production_records (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      line_id INTEGER NOT NULL,
      machine_id INTEGER,
      production_date TEXT NOT NULL,
      shift INTEGER NOT NULL,
      production_time TEXT NOT NULL,
      production_ok INTEGER NOT NULL DEFAULT 0,
      reject_qty INTEGER NOT NULL DEFAULT 0,
      operator_name TEXT NOT NULL,
      notes TEXT,
      created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
      FOREIGN KEY (line_id) REFERENCES production_lines (id),
      FOREIGN KEY (machine_id) REFERENCES machines (id)
    );

    CREATE TABLE IF NOT EXISTS machine_problems (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      problem_code TEXT NOT NULL UNIQUE,
      line_id INTEGER NOT NULL,
      machine_id INTEGER NOT NULL,
      problem_category TEXT NOT NULL,
      description TEXT NOT NULL,
      impact TEXT NOT NULL,
      reported_by INTEGER,
      reported_by_legacy TEXT,
      photo_url TEXT,
      problem_status TEXT NOT NULL DEFAULT 'OPEN',
      reported_at TEXT NOT NULL,
      resolved_at TEXT,
      resolved_by INTEGER,
      approved_by INTEGER,
      approved_at TEXT,
      approval_note TEXT,
      updated_by INTEGER,
      updated_by_legacy TEXT,
      FOREIGN KEY (reported_by) REFERENCES users(id),
      FOREIGN KEY (resolved_by) REFERENCES users(id),
      FOREIGN KEY (approved_by) REFERENCES users(id),
      FOREIGN KEY (updated_by) REFERENCES users(id),
      FOREIGN KEY (line_id) REFERENCES production_lines (id),
      FOREIGN KEY (machine_id) REFERENCES machines (id)
    );

    CREATE TABLE IF NOT EXISTS request_audit_logs (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      request_id TEXT NOT NULL UNIQUE,
      user_id INTEGER,
      username TEXT,
      display_name TEXT,
      role TEXT,
      method TEXT NOT NULL,
      path TEXT NOT NULL,
      query_json TEXT,
      request_body TEXT,
      response_status INTEGER NOT NULL,
      response_body TEXT,
      duration_ms INTEGER NOT NULL DEFAULT 0,
      client_ip TEXT,
      created_at TEXT NOT NULL
    );

    CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON request_audit_logs(created_at DESC);
    CREATE INDEX IF NOT EXISTS idx_audit_logs_user_created ON request_audit_logs(user_id, created_at DESC);

  `);

  migrateMachineProblems();
  db.prepare("UPDATE machine_problems SET problem_status='IN_PROGRESS' WHERE problem_status='IN PROGRESS'").run();

  // Check if already seeded
  const checkLine = db.prepare('SELECT COUNT(*) as count FROM production_lines').get();
  if (checkLine.count === 0) {
    seedData(true);
  }
}

function migrateMachineProblems() {
  const columns = db.prepare('PRAGMA table_info(machine_problems)').all();
  const byName = new Map(columns.map(column => [column.name, column]));
  const foreignKeys = db.prepare('PRAGMA foreign_key_list(machine_problems)').all();
  const hasUserFks = ['reported_by', 'resolved_by', 'approved_by', 'updated_by'].every(column =>
    foreignKeys.some(fk => fk.from === column && fk.table === 'users' && fk.to === 'id'));
  const requiredColumns = ['resolved_by', 'approved_by', 'approved_at', 'approval_note'];
  const typedUserColumns = ['reported_by', 'resolved_by', 'approved_by', 'updated_by'].every(column => byName.get(column)?.type === 'INTEGER');
  if (typedUserColumns && requiredColumns.every(column => byName.has(column)) && hasUserFks) return;

  const rows = db.prepare('SELECT * FROM machine_problems').all();
  const userByName = new Map(db.prepare('SELECT id, display_name FROM users').all().map(user => [user.display_name.toLowerCase(), user.id]));
  const userIds = new Set(userByName.values());
  db.exec('PRAGMA foreign_keys = OFF; BEGIN IMMEDIATE;');
  try {
    db.exec(`CREATE TABLE machine_problems_new (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      problem_code TEXT NOT NULL UNIQUE,
      line_id INTEGER NOT NULL,
      machine_id INTEGER NOT NULL,
      problem_category TEXT NOT NULL,
      description TEXT NOT NULL,
      impact TEXT NOT NULL,
      reported_by INTEGER,
      reported_by_legacy TEXT,
      photo_url TEXT,
      problem_status TEXT NOT NULL DEFAULT 'OPEN',
      reported_at TEXT NOT NULL,
      resolved_at TEXT,
      resolved_by INTEGER,
      approved_by INTEGER,
      approved_at TEXT,
      approval_note TEXT,
      updated_by INTEGER,
      updated_by_legacy TEXT,
      FOREIGN KEY (reported_by) REFERENCES users(id),
      FOREIGN KEY (resolved_by) REFERENCES users(id),
      FOREIGN KEY (approved_by) REFERENCES users(id),
      FOREIGN KEY (updated_by) REFERENCES users(id),
      FOREIGN KEY (line_id) REFERENCES production_lines(id),
      FOREIGN KEY (machine_id) REFERENCES machines(id)
    );`);
    const insert = db.prepare(`INSERT INTO machine_problems_new (
      id, problem_code, line_id, machine_id, problem_category, description, impact,
      reported_by, reported_by_legacy, photo_url, problem_status, reported_at, resolved_at,
      resolved_by, approved_by, approved_at, approval_note, updated_by, updated_by_legacy
    ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)`);
    const legacyNames = value => value === null || value === undefined ? null : String(value);
    for (const row of rows) {
      const oldReported = row.reported_by_legacy ?? row.reported_by;
      const oldUpdated = row.updated_by_legacy ?? row.updated_by;
      const userId = value => Number.isInteger(value)
        ? (userIds.has(value) ? value : null)
        : userByName.get(String(value || '').toLowerCase()) || null;
      insert.run(row.id, row.problem_code, row.line_id, row.machine_id, row.problem_category,
        row.description, row.impact, userId(row.reported_by), legacyNames(oldReported), row.photo_url,
        row.problem_status, row.reported_at, row.resolved_at, row.resolved_by || null,
        row.approved_by || null, row.approved_at || null, row.approval_note || null,
        userId(row.updated_by), legacyNames(oldUpdated));
    }
    db.exec('DROP TABLE machine_problems; ALTER TABLE machine_problems_new RENAME TO machine_problems; COMMIT; PRAGMA foreign_keys = ON;');
  } catch (error) {
    db.exec('ROLLBACK; PRAGMA foreign_keys = ON;');
    throw error;
  }
}

function seedData(force = false) {
  if (force) {
    db.exec(`
      DELETE FROM machine_problems;
      DELETE FROM production_records;
      DELETE FROM machines;
      DELETE FROM production_lines;
      DELETE FROM sqlite_sequence WHERE name IN ('machine_problems', 'production_records', 'machines', 'production_lines');
    `);
  }

  console.log('Seeding initial manufacturing monitoring data...');
  const today = new Date().toISOString().slice(0, 10);

  // 1. Seed 10 Production Lines
  const insertLine = db.prepare(`
    INSERT INTO production_lines (id, line_code, line_name, description, daily_target, is_active)
    VALUES (?, ?, ?, ?, ?, 1)
  `);

  for (let i = 1; i <= 10; i++) {
    const code = `L${String(i).padStart(2, '0')}`;
    const name = `Line ${String(i).padStart(2, '0')}`;
    insertLine.run(i, code, name, `Production Line ${i}`, 1000);
  }

  // 2. Seed 100 Machines (10 per line)
  const insertMachine = db.prepare(`
    INSERT INTO machines (id, line_id, machine_code, machine_name, status)
    VALUES (?, ?, ?, ?, ?)
  `);

  let machineId = 1;
  for (let lineId = 1; lineId <= 10; lineId++) {
    for (let m = 1; m <= 10; m++) {
      const lineCode = `L${String(lineId).padStart(2, '0')}`;
      const machineCode = `${lineCode}-M${String(m).padStart(2, '0')}`;
      const machineName = `Machine ${String(m).padStart(2, '0')}`;
      
      // Default status RUNNING; special conditions based on PRD §8.4 & §8.6
      let status = 'RUNNING';
      if (lineId === 2 && m === 3) status = 'STOP';         // P001: L02-M03 Sensor Stop Produksi
      if (lineId === 2 && m === 5) status = 'PROBLEM';      // P002: L02-M05 Reduced Speed
      if (lineId === 2 && m === 10) status = 'MAINTENANCE'; // PRD §8.4: 7 Running, 1 Stop, 1 Problem, 1 Maint
      if (lineId === 4 && m === 7) status = 'PROBLEM';      // P003: L04-M07 Tekanan rendah
      if (lineId === 5 && m === 2) status = 'PROBLEM';      // P004: L05-M02 Kualitas tidak sesuai

      insertMachine.run(machineId, lineId, machineCode, machineName, status);
      machineId++;
    }
  }

  // 3. Seed Initial 5 Problems (P001 - P005)
  const insertProblem = db.prepare(`
    INSERT INTO machine_problems (
      problem_code, line_id, machine_id, problem_category, description, impact,
      reported_by, reported_by_legacy, photo_url, problem_status, reported_at, resolved_at, updated_by_legacy
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);

  const getMachineId = (lineNum, machineNum) => (lineNum - 1) * 10 + machineNum;

  insertProblem.run(
    'P001', 2, getMachineId(2, 3), 'Sensor', 'Sensor tidak mendeteksi produk pada conveyor utama',
    'Stop Produksi', null, 'Operator Budi', null, 'OPEN', `${today} 08:30:00`, null, null
  );
  insertProblem.run(
    'P002', 2, getMachineId(2, 5), 'Mechanical', 'Motor conveyor panas',
    'Reduced Speed', null, 'Operator Budi', null, 'IN_PROGRESS', `${today} 09:15:00`, null, 'Teknisi Rudi'
  );
  insertProblem.run(
    'P003', 4, getMachineId(4, 7), 'Mechanical', 'Tekanan pneumatik rendah',
    'Reduced Speed', null, 'Operator Anton', null, 'OPEN', `${today} 10:00:00`, null, null
  );
  insertProblem.run(
    'P004', 5, getMachineId(5, 2), 'Quality', 'Hasil produk tidak sesuai',
    'Minor', null, 'Operator Citra', null, 'OPEN', `${today} 10:45:00`, null, null
  );
  insertProblem.run(
    'P005', 9, getMachineId(9, 4), 'Mechanical', 'Mesin mengalami vibrasi',
    'Stop Produksi', null, 'Operator Hendra', null, 'RESOLVED', `${today} 07:30:00`, `${today} 09:00:00`, 'Teknisi Rudi'
  );

  // 4. Seed Production Records matching PRD §6.2 example:
  // Line 01: 950, Line 02: 820, Line 03: 1020, Line 04: 900, Line 05: 750,
  // Line 06: 980, Line 07: 870, Line 08: 1050, Line 09: 920, Line 10: 880
  // Total = 9,140
  const insertProduction = db.prepare(`
    INSERT INTO production_records (
      line_id, machine_id, production_date, shift, production_time,
      production_ok, reject_qty, operator_name, notes, created_at
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);

  // Line 02 machine breakdown matching PRD & prompt: 100/95/0/100/0/90/85/100/100/50 (= 720)
  // plus All Line record of 100 OK to total 820 OK.
  const line2Breakdown = [100, 95, 0, 100, 0, 90, 85, 100, 100, 50];
  line2Breakdown.forEach((ok, idx) => {
    const mId = getMachineId(2, idx + 1);
    const reject = ok > 0 ? Math.max(1, Math.floor(ok * 0.03)) : 0;
    insertProduction.run(
      2, mId, today, 1, '10:00', ok, reject, 'Operator L02',
      `Production seed Machine ${String(idx + 1).padStart(2, '0')}`, `${today} 10:00:00`
    );
  });

  // All Line record for Line 02: 100 OK + 3 Reject
  insertProduction.run(
    2, null, today, 1, '10:15', 100, 3, 'Operator L02',
    'Line 02 All Line Aggregate Batch', `${today} 10:15:00`
  );

  // Other lines: distribute records across machines to exactly reach target numbers
  const otherLines = [
    { line: 1, ok: 950 },
    { line: 3, ok: 1020 },
    { line: 4, ok: 900 },
    { line: 5, ok: 750 },
    { line: 6, ok: 980 },
    { line: 7, ok: 870 },
    { line: 8, ok: 1050 },
    { line: 9, ok: 920 },
    { line: 10, ok: 880 }
  ];

  otherLines.forEach(item => {
    const basePerMachine = Math.floor(item.ok / 10);
    const remainder = item.ok % 10;
    for (let m = 1; m <= 10; m++) {
      const ok = basePerMachine + (m <= remainder ? 1 : 0);
      const mId = getMachineId(item.line, m);
      const reject = Math.max(1, Math.floor(ok * 0.03));
      insertProduction.run(
        item.line, mId, today, 1, '10:30', ok, reject, `Operator L${String(item.line).padStart(2, '0')}`,
        'Initial shift 1 production', `${today} 10:30:00`
      );
    }
  });

  console.log('Seeding completed successfully.');
}

module.exports = {
  db,
  initDb,
  seedData
};
