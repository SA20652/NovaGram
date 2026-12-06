CREATE TABLE IF NOT EXISTS badges (
  user_id TEXT PRIMARY KEY NOT NULL,
  document_id INTEGER NOT NULL,
  text TEXT,
  updated_at TEXT NOT NULL,
  updated_by TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_badges_updated_at ON badges(updated_at);

CREATE TABLE IF NOT EXISTS badge_audit (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id TEXT NOT NULL,
  action TEXT NOT NULL,
  document_id INTEGER,
  text TEXT,
  actor_id TEXT NOT NULL,
  created_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_badge_audit_user_id ON badge_audit(user_id);