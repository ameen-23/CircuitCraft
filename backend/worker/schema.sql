PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS projects (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  category TEXT NOT NULL,
  difficulty TEXT DEFAULT 'Beginner',
  summary TEXT DEFAULT '',
  estimated_cost_inr INTEGER,
  cost_status TEXT NOT NULL DEFAULT 'unverified',
  published INTEGER NOT NULL DEFAULT 0,
  created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS project_components (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  project_id TEXT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  component_name TEXT NOT NULL,
  quantity INTEGER NOT NULL DEFAULT 1,
  notes TEXT DEFAULT ''
);
CREATE TABLE IF NOT EXISTS project_guides (
  project_id TEXT PRIMARY KEY REFERENCES projects(id) ON DELETE CASCADE,
  arduino_code TEXT DEFAULT '',
  python_code TEXT DEFAULT '',
  wiring_text TEXT DEFAULT '',
  build_steps TEXT DEFAULT '',
  troubleshooting TEXT DEFAULT '',
  safety_notes TEXT DEFAULT '',
  video_embed_url TEXT DEFAULT ''
);
CREATE INDEX IF NOT EXISTS idx_projects_category ON projects(category);
CREATE INDEX IF NOT EXISTS idx_projects_published ON projects(published);
