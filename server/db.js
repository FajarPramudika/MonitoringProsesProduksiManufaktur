const { DatabaseSync } = require('node:sqlite');
const path = require('path');
const fs = require('fs');

const dbPath = path.join(__dirname, 'production_monitoring.db');
const db = new DatabaseSync(dbPath);

function initDb() {
  db.exec(`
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
      reported_by TEXT NOT NULL,
      photo_url TEXT,
      problem_status TEXT NOT NULL DEFAULT 'OPEN',
      reported_at TEXT NOT NULL,
      resolved_at TEXT,
      updated_by TEXT,
      FOREIGN KEY (line_id) REFERENCES production_lines (id),
      FOREIGN KEY (machine_id) REFERENCES machines (id)
    );
  `);

  // Check if already seeded
  const checkLine = db.prepare('SELECT COUNT(*) as count FROM production_lines').get();
  if (checkLine.count === 0) {
    seedData(true);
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
      reported_by, photo_url, problem_status, reported_at, resolved_at, updated_by
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);

  const getMachineId = (lineNum, machineNum) => (lineNum - 1) * 10 + machineNum;

  insertProblem.run(
    'P001', 2, getMachineId(2, 3), 'Sensor', 'Sensor tidak mendeteksi produk pada conveyor utama',
    'Stop Produksi', 'Operator Budi', null, 'OPEN', `${today} 08:30:00`, null, null
  );
  insertProblem.run(
    'P002', 2, getMachineId(2, 5), 'Mechanical', 'Motor conveyor panas',
    'Reduced Speed', 'Operator Budi', null, 'IN PROGRESS', `${today} 09:15:00`, null, 'Teknisi Rudi'
  );
  insertProblem.run(
    'P003', 4, getMachineId(4, 7), 'Mechanical', 'Tekanan pneumatik rendah',
    'Reduced Speed', 'Operator Anton', null, 'OPEN', `${today} 10:00:00`, null, null
  );
  insertProblem.run(
    'P004', 5, getMachineId(5, 2), 'Quality', 'Hasil produk tidak sesuai',
    'Minor', 'Operator Citra', null, 'OPEN', `${today} 10:45:00`, null, null
  );
  insertProblem.run(
    'P005', 9, getMachineId(9, 4), 'Mechanical', 'Mesin mengalami vibrasi',
    'Stop Produksi', 'Operator Hendra', null, 'RESOLVED', `${today} 07:30:00`, `${today} 09:00:00`, 'Teknisi Rudi'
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
