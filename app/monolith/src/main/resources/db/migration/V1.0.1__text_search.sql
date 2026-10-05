CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS ltree;
-- FIXME [before-prod] the tsvector is constructed assuming 'english' as the language. Ideally it
-- needs to be dynamically chosen based on the actual language...
ALTER TABLE space
DROP COLUMN search_vector,
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    setweight(to_tsvector('english',coalesce(name, '')), 'A') ||
    setweight(to_tsvector('english',coalesce(description, '')), 'B')
  ) STORED;
CREATE INDEX spaces_search_vector_idx ON space USING GIN (search_vector);

-- TODO [feature] if possible, make text search more flexible by also including related information
--  (e.g, assigned label names & descriptions, creator full name)
ALTER TABLE task
DROP COLUMN search_vector,
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    setweight(to_tsvector('english',coalesce(title, '')), 'A') ||
    setweight(to_tsvector('english',coalesce(statement, '')), 'B')
  ) STORED;
CREATE INDEX tasks_search_vector_idx ON task USING GIN (search_vector);

-- TODO [feature] include topic creator full name, assigned label names & descriptions
ALTER TABLE topic
DROP COLUMN search_vector,
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    setweight(to_tsvector('english',coalesce(title, '')), 'A') ||
    setweight(to_tsvector('english',coalesce(body, '')), 'B')
  ) STORED;
CREATE INDEX topics_search_vector_idx ON topic USING GIN (search_vector);

-- TODO [feature] include assigned label names & descriptions
ALTER TABLE faq
DROP COLUMN search_vector,
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    setweight(to_tsvector('english',coalesce(question, '')), 'A') ||
    setweight(to_tsvector('english',coalesce(answer, '')), 'B')
  ) STORED;
CREATE INDEX faqs_search_vector_idx ON faq USING GIN (search_vector);