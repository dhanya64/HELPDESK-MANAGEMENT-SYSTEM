USE technova_helpdesk;

SET @is_active_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'is_active'
);

SET @add_is_active_sql = IF(
    @is_active_column_exists = 0,
    'ALTER TABLE users ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE',
    'SELECT 1'
);

PREPARE add_is_active_statement FROM @add_is_active_sql;
EXECUTE add_is_active_statement;
DEALLOCATE PREPARE add_is_active_statement;
