const express = require('express');
const cors = require('cors');
const multer = require('multer');
const path = require('path');
const fs = require('fs');
const { db, initDb } = require('./db');

const app = express();
const PORT = process.env.PORT || 3000;

// Setup directories
const uploadsDir = path.join(__dirname, 'uploads', 'problems');
fs.mkdirSync(uploadsDir, { recursive: true });

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// Multer storage for problem photo uploads
const storage = multer.diskStorage({
  destination: (req, file, cb) => cb(null, uploadsDir),
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname) || '.jpg';
    const uniqueName = `problem_${Date.now()}_${Math.round(Math.random() * 1e4)}${ext}`;
    cb(null, uniqueName);
  }
});
const upload = multer({
  storage,
  limits: { fileSize: 5 * 1024 * 1024 } // 5MB max
});

// Initialize database & seed
initDb();

// Helper to determine Line Status
function calculateLineStatus(actual, target, hourFraction = 0.5) {
  if (actual >= target) return 'ACHIEVED';
  const expectedFraction = Math.max(0, hourFraction - 0.1); // tolerance 10 points
  const currentAchievementFraction = target > 0 ? (actual / target) : 0;
  if (currentAchievementFraction < expectedFraction) {
    return 'BEHIND TARGET';
  }
  return 'ON PROGRESS';
}

// ==========================================
// API ROUTES
// ==========================================

// 1. GET /api/dashboard
app.get('/api/dashboard', (req, res) => {
  try {
    const date = req.query.date || new Date().toISOString().slice(0, 10);

    // Summary queries
    const totalLines = db.prepare('SELECT COUNT(*) as count FROM production_lines WHERE is_active = 1').get().count;
    const totalMachines = db.prepare('SELECT COUNT(*) as count FROM machines').get().count;

    const prodSummary = db.prepare(`
      SELECT 
        COALESCE(SUM(production_ok), 0) as total_ok,
        COALESCE(SUM(reject_qty), 0) as total_reject
      FROM production_records
      WHERE production_date = ?
    `).get(date);

    const totalTarget = totalLines * 1000;
    const totalActual = Number(prodSummary.total_ok);
    const totalAchievement = totalTarget > 0 ? ((totalActual / totalTarget) * 100) : 0;

    // Active problems (OPEN or IN PROGRESS)
    const activeProblems = db.prepare(`
      SELECT p.*, l.line_name, l.line_code, m.machine_name, m.machine_code
      FROM machine_problems p
      JOIN production_lines l ON p.line_id = l.id
      JOIN machines m ON p.machine_id = m.id
      WHERE p.problem_status IN ('OPEN', 'IN PROGRESS')
      ORDER BY p.reported_at DESC
    `).all();

    // Line breakdown for 10 lines
    const lines = db.prepare('SELECT * FROM production_lines WHERE is_active = 1 ORDER BY id ASC').all();
    let normalLinesCount = 0;
    let problemLinesCount = 0;

    const lineSummaries = lines.map(line => {
      const lineProd = db.prepare(`
        SELECT 
          COALESCE(SUM(production_ok), 0) as line_ok,
          COALESCE(SUM(reject_qty), 0) as line_reject
        FROM production_records
        WHERE line_id = ? AND production_date = ?
      `).get(line.id, date);

      const lineProblems = db.prepare(`
        SELECT COUNT(*) as count 
        FROM machine_problems 
        WHERE line_id = ? AND problem_status IN ('OPEN', 'IN PROGRESS')
      `).get(line.id).count;

      const lineTotalProblems = db.prepare(`
        SELECT COUNT(*) as count 
        FROM machine_problems 
        WHERE line_id = ? AND date(reported_at) = ?
      `).get(line.id, date).count;

      const lineActual = Number(lineProd.line_ok);
      const lineTarget = Number(line.daily_target);
      const gap = lineActual - lineTarget;
      const achievement = lineTarget > 0 ? ((lineActual / lineTarget) * 100) : 0;
      const status = calculateLineStatus(lineActual, lineTarget);

      if (lineProblems > 0) {
        problemLinesCount++;
      } else {
        normalLinesCount++;
      }

      return {
        id: line.id,
        line_code: line.line_code,
        line_name: line.line_name,
        target: lineTarget,
        actual: lineActual,
        gap: gap,
        achievement: Number(achievement.toFixed(2)),
        status: status,
        active_problems: lineProblems,
        total_problems_today: lineTotalProblems
      };
    });

    res.json({
      success: true,
      data: {
        summary: {
          total_lines: totalLines,
          total_machines: totalMachines,
          today_production_ok: totalActual,
          today_reject_qty: Number(prodSummary.total_reject),
          total_target: totalTarget,
          total_achievement: Number(totalAchievement.toFixed(2)),
          normal_lines_count: normalLinesCount,
          problem_lines_count: problemLinesCount,
          active_problems_count: activeProblems.length
        },
        lines: lineSummaries,
        recent_problems: activeProblems
      }
    });
  } catch (error) {
    console.error('Error /api/dashboard:', error);
    res.status(500).json({ success: false, message: error.message });
  }
});

// 2. GET /api/lines
app.get('/api/lines', (req, res) => {
  try {
    const date = req.query.date || new Date().toISOString().slice(0, 10);
    const shift = req.query.shift;

    const lines = db.prepare('SELECT * FROM production_lines WHERE is_active = 1 ORDER BY id ASC').all();

    const result = lines.map(line => {
      let prodQuery = 'SELECT COALESCE(SUM(production_ok), 0) as line_ok, COALESCE(SUM(reject_qty), 0) as line_reject FROM production_records WHERE line_id = ? AND production_date = ?';
      const params = [line.id, date];
      if (shift) {
        prodQuery += ' AND shift = ?';
        params.push(shift);
      }
      const prod = db.prepare(prodQuery).get(...params);

      const totalMachines = db.prepare('SELECT COUNT(*) as count FROM machines WHERE line_id = ?').get(line.id).count;
      const problemMachines = db.prepare(`
        SELECT COUNT(DISTINCT machine_id) as count 
        FROM machine_problems 
        WHERE line_id = ? AND problem_status IN ('OPEN', 'IN PROGRESS')
      `).get(line.id).count;

      const actual = Number(prod.line_ok);
      const target = Number(line.daily_target);
      const gap = actual - target;
      const achievement = target > 0 ? (actual / target) * 100 : 0;
      const status = calculateLineStatus(actual, target);

      return {
        id: line.id,
        line_code: line.line_code,
        line_name: line.line_name,
        description: line.description,
        daily_target: target,
        actual: actual,
        gap: gap,
        achievement: Number(achievement.toFixed(2)),
        status: status,
        total_machines: totalMachines,
        problem_machines_count: problemMachines
      };
    });

    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// 3. GET /api/lines/:id/machines
app.get('/api/lines/:id/machines', (req, res) => {
  try {
    const lineId = req.params.id;
    const date = req.query.date || new Date().toISOString().slice(0, 10);

    const line = db.prepare('SELECT * FROM production_lines WHERE id = ?').get(lineId);
    if (!line) {
      return res.status(404).json({ success: false, message: 'Line not found' });
    }

    const machines = db.prepare('SELECT * FROM machines WHERE line_id = ? ORDER BY id ASC').all(lineId);

    const machineList = machines.map(m => {
      // Machine today production
      const prod = db.prepare(`
        SELECT COALESCE(SUM(production_ok), 0) as total_ok, COALESCE(SUM(reject_qty), 0) as total_reject
        FROM production_records
        WHERE machine_id = ? AND production_date = ?
      `).get(m.id, date);

      // Active problem for machine if any
      const activeProblem = db.prepare(`
        SELECT * FROM machine_problems
        WHERE machine_id = ? AND problem_status IN ('OPEN', 'IN PROGRESS')
        ORDER BY reported_at DESC LIMIT 1
      `).get(m.id);

      return {
        id: m.id,
        line_id: m.line_id,
        machine_code: m.machine_code,
        machine_name: m.machine_name,
        status: m.status,
        today_production: Number(prod.total_ok),
        today_reject: Number(prod.total_reject),
        active_problem: activeProblem || null
      };
    });

    // Summary counts per status
    const summary = {
      running: machineList.filter(m => m.status === 'RUNNING').length,
      stop: machineList.filter(m => m.status === 'STOP').length,
      problem: machineList.filter(m => m.status === 'PROBLEM').length,
      maintenance: machineList.filter(m => m.status === 'MAINTENANCE').length
    };

    res.json({
      success: true,
      data: {
        line: line,
        summary: summary,
        machines: machineList
      }
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// 4. GET & POST /api/production
app.get('/api/production', (req, res) => {
  try {
    const { line_id, machine_id, date, shift } = req.query;
    let query = `
      SELECT r.*, l.line_name, l.line_code, m.machine_name, m.machine_code
      FROM production_records r
      JOIN production_lines l ON r.line_id = l.id
      LEFT JOIN machines m ON r.machine_id = m.id
      WHERE 1=1
    `;
    const params = [];
    if (line_id) { query += ' AND r.line_id = ?'; params.push(line_id); }
    if (machine_id) { query += ' AND r.machine_id = ?'; params.push(machine_id); }
    if (date) { query += ' AND r.production_date = ?'; params.push(date); }
    if (shift) { query += ' AND r.shift = ?'; params.push(shift); }

    query += ' ORDER BY r.created_at DESC';

    const records = db.prepare(query).all(...params);
    res.json({ success: true, data: records });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.post('/api/production', (req, res) => {
  try {
    const {
      line_id,
      machine_id,
      production_date,
      shift,
      production_time,
      production_ok,
      reject_qty,
      operator_name,
      notes
    } = req.body;

    if (!line_id || !production_date || !shift || !production_time || operator_name === undefined) {
      return res.status(422).json({
        success: false,
        message: 'Validasi gagal: Harap lengkapi semua field yang wajib diisi.'
      });
    }

    const okNum = parseInt(production_ok, 10);
    const rejectNum = parseInt(reject_qty, 10);

    if (isNaN(okNum) || okNum < 0 || isNaN(rejectNum) || rejectNum < 0) {
      return res.status(422).json({
        success: false,
        message: 'Nilai Produksi OK dan Reject harus berupa angka >= 0.'
      });
    }

    const insert = db.prepare(`
      INSERT INTO production_records (
        line_id, machine_id, production_date, shift, production_time,
        production_ok, reject_qty, operator_name, notes
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    `);

    const result = insert.run(
      line_id,
      machine_id && machine_id !== '' && machine_id !== '0' ? machine_id : null,
      production_date,
      shift,
      production_time,
      okNum,
      rejectNum,
      operator_name,
      notes || null
    );

    const newRecord = db.prepare('SELECT * FROM production_records WHERE id = ?').get(result.lastInsertRowid);
    res.status(201).json({
      success: true,
      message: 'Data produksi berhasil disimpan.',
      data: newRecord
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// 5. GET, POST, PUT /api/problems
app.get('/api/problems', (req, res) => {
  try {
    const { line_id, machine_id, status, date } = req.query;
    let query = `
      SELECT p.*, l.line_name, l.line_code, m.machine_name, m.machine_code
      FROM machine_problems p
      JOIN production_lines l ON p.line_id = l.id
      JOIN machines m ON p.machine_id = m.id
      WHERE 1=1
    `;
    const params = [];
    if (line_id) { query += ' AND p.line_id = ?'; params.push(line_id); }
    if (machine_id) { query += ' AND p.machine_id = ?'; params.push(machine_id); }
    if (status) { query += ' AND p.problem_status = ?'; params.push(status); }
    if (date) { query += ' AND date(p.reported_at) = ?'; params.push(date); }

    query += ' ORDER BY p.reported_at DESC';

    const records = db.prepare(query).all(...params);
    res.json({ success: true, data: records });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.post('/api/problems', (req, res) => {
  try {
    const {
      line_id,
      machine_id,
      problem_category,
      description,
      impact,
      reported_by,
      photo_url,
      reported_at
    } = req.body;

    if (!line_id || !machine_id || !problem_category || !description || !impact || !reported_by) {
      return res.status(422).json({
        success: false,
        message: 'Validasi gagal: Harap lengkapi semua data wajib problem mesin.'
      });
    }

    if (description.trim().length < 10) {
      return res.status(422).json({
        success: false,
        message: 'Deskripsi problem minimal 10 karakter.'
      });
    }

    // Generate problem code
    const count = db.prepare('SELECT COUNT(*) as count FROM machine_problems').get().count;
    const problemCode = `P${String(count + 1).padStart(3, '0')}`;
    const reportTime = reported_at || new Date().toISOString().replace('T', ' ').slice(0, 19);

    const insert = db.prepare(`
      INSERT INTO machine_problems (
        problem_code, line_id, machine_id, problem_category, description,
        impact, reported_by, photo_url, problem_status, reported_at
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'OPEN', ?)
    `);

    const result = insert.run(
      problemCode,
      line_id,
      machine_id,
      problem_category,
      description,
      impact,
      reported_by,
      photo_url || null,
      reportTime
    );

    // Update machine status based on impact
    if (impact === 'Stop Produksi') {
      db.prepare("UPDATE machines SET status = 'STOP' WHERE id = ?").run(machine_id);
    } else {
      db.prepare("UPDATE machines SET status = 'PROBLEM' WHERE id = ?").run(machine_id);
    }

    const created = db.prepare('SELECT * FROM machine_problems WHERE id = ?').get(result.lastInsertRowid);

    res.status(201).json({
      success: true,
      message: 'Problem mesin berhasil dilaporkan.',
      data: created
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

app.put('/api/problems/:id', (req, res) => {
  try {
    const id = req.params.id;
    const { problem_status, updated_by } = req.body;

    if (!problem_status || !['OPEN', 'IN PROGRESS', 'RESOLVED'].includes(problem_status)) {
      return res.status(422).json({
        success: false,
        message: "Status tidak valid. Pilihan: 'OPEN', 'IN PROGRESS', 'RESOLVED'."
      });
    }

    const existing = db.prepare('SELECT * FROM machine_problems WHERE id = ?').get(id);
    if (!existing) {
      return res.status(404).json({ success: false, message: 'Problem tidak ditemukan' });
    }

    let resolvedAt = existing.resolved_at;
    if (problem_status === 'RESOLVED' && !resolvedAt) {
      resolvedAt = new Date().toISOString().replace('T', ' ').slice(0, 19);
    } else if (problem_status !== 'RESOLVED') {
      resolvedAt = null;
    }

    db.prepare(`
      UPDATE machine_problems 
      SET problem_status = ?, updated_by = ?, resolved_at = ?
      WHERE id = ?
    `).run(problem_status, updated_by || 'User', resolvedAt, id);

    // If RESOLVED, check if there are other active problems on the machine
    if (problem_status === 'RESOLVED') {
      const otherActive = db.prepare(`
        SELECT COUNT(*) as count 
        FROM machine_problems 
        WHERE machine_id = ? AND problem_status IN ('OPEN', 'IN PROGRESS')
      `).get(existing.machine_id).count;

      if (otherActive === 0) {
        db.prepare("UPDATE machines SET status = 'RUNNING' WHERE id = ?").run(existing.machine_id);
      }
    } else if (existing.impact === 'Stop Produksi') {
      db.prepare("UPDATE machines SET status = 'STOP' WHERE id = ?").run(existing.machine_id);
    } else {
      db.prepare("UPDATE machines SET status = 'PROBLEM' WHERE id = ?").run(existing.machine_id);
    }

    const updated = db.prepare('SELECT * FROM machine_problems WHERE id = ?').get(id);

    res.json({
      success: true,
      message: `Status problem berhasil diubah menjadi ${problem_status}`,
      data: updated
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// 6. POST /api/uploads (photo multipart)
app.post('/api/uploads', upload.single('photo'), (req, res) => {
  try {
    if (!req.file) {
      return res.status(400).json({ success: false, message: 'File foto tidak ditemukan.' });
    }
    const relativeUrl = `/uploads/problems/${req.file.filename}`;
    res.json({
      success: true,
      message: 'Foto berhasil diunggah.',
      data: {
        photo_url: relativeUrl,
        filename: req.file.filename,
        size: req.file.size
      }
    });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// 7. PUT /api/machines/:id/status (for maintenance/running override)
app.put('/api/machines/:id/status', (req, res) => {
  try {
    const id = req.params.id;
    const { status } = req.body;
    if (!['RUNNING', 'STOP', 'PROBLEM', 'MAINTENANCE'].includes(status)) {
      return res.status(422).json({ success: false, message: 'Status mesin tidak valid' });
    }
    db.prepare('UPDATE machines SET status = ? WHERE id = ?').run(status, id);
    const updated = db.prepare('SELECT * FROM machines WHERE id = ?').get(id);
    res.json({ success: true, data: updated });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
});

// Start Server
if (require.main === module) {
  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Manufacturing Monitoring API running on http://0.0.0.0:${PORT}`);
    console.log(`Local Access: http://localhost:${PORT}`);
    console.log(`Android Emulator Access: http://10.0.2.2:${PORT}`);
  });
}

module.exports = app;
