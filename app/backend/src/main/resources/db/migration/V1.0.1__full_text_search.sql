-- FIXME [before-prod] the tsvector is constructed assuming 'english' as the language. Ideally it
-- needs to be dynamically chosen based on the actual language...
ALTER TABLE space
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    to_tsvector(
      'english',
      coalesce(name, '') || ' ' || coalesce(description, '')
    )
  ) STORED;

CREATE INDEX spaces_search_vector_idx ON space USING GIN (search_vector);

ALTER TABLE task
ADD COLUMN search_vector tsvector
  GENERATED ALWAYS AS (
    to_tsvector(
      'english',
      coalesce(title, '') || ' ' || coalesce(statement, '')
    )
  ) STORED;

CREATE INDEX tasks_search_vector_idx ON task USING GIN (search_vector);
