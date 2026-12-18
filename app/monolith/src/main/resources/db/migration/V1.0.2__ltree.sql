CREATE EXTENSION IF NOT EXISTS ltree;

-- FIXME [performance] fuzzy finding (trgm) should prioritize name -> then path
-- Trigrams are more flexible for 'fuzzy finding' than FTS.
ALTER TABLE resource
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;
CREATE INDEX resource_full_path_trgm_idx ON resource USING GIN (CAST(full_path AS text) gin_trgm_ops);
CREATE INDEX resource_full_path_ltree_idx ON resource USING GIST (full_path);

ALTER TABLE label
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;
CREATE INDEX label_full_path_idx ON label USING GIST (full_path);

ALTER TABLE topic_message
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;
CREATE INDEX topic_message_full_path_idx ON topic_message USING GIST (full_path);
