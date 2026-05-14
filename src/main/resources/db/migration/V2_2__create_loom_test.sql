CREATE TABLE IF NOT EXISTS loom (
    id        UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    author    VARCHAR(255) NOT NULL,
    framework VARCHAR(255) NOT NULL
);

INSERT INTO loom (author, framework)
SELECT 'author_' || i, 'framework_' || i
FROM generate_series(1, 100) AS i;