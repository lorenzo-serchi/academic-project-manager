-- FIXME [performance] add missing ltree indexes
CREATE EXTENSION IF NOT EXISTS ltree;

--  FIXME [performance] there is no need for this column (redundant data) -> fuzzy finding should
--   prioritize name -> then path (create 2 indexes on each column, each with an appropriate weight)
-- Trigrams are more flexible for 'fuzzy finding' than FTS.
ALTER TABLE resource
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;
CREATE INDEX resource_paths_trgm_idx ON resource USING GIN (CAST(full_path AS text) gin_trgm_ops);

ALTER TABLE label
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;

ALTER TABLE topic_message
DROP COLUMN full_path,
ADD COLUMN full_path ltree
  GENERATED ALWAYS AS (path || name) STORED;
