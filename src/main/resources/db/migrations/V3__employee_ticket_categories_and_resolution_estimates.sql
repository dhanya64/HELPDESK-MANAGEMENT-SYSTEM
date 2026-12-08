USE technova_helpdesk;

UPDATE users
SET role = 'EMPLOYEE'
WHERE role = 'CUSTOMER';

ALTER TABLE users
    MODIFY COLUMN role VARCHAR(30) NOT NULL DEFAULT 'EMPLOYEE';

ALTER TABLE tickets
    ADD COLUMN location VARCHAR(120) NULL AFTER category,
    ADD COLUMN other_category_description VARCHAR(500) NULL AFTER location,
    ADD COLUMN estimated_min_hours DECIMAL(8,2) NULL AFTER other_category_description,
    ADD COLUMN estimated_max_hours DECIMAL(8,2) NULL AFTER estimated_min_hours,
    ADD COLUMN expected_resolution_at DATETIME NULL AFTER estimated_max_hours;

CREATE TABLE ticket_categories (
    category_code VARCHAR(80) PRIMARY KEY,
    estimate_min_hours DECIMAL(8,2) NULL,
    estimate_max_hours DECIMAL(8,2) NULL,
    assessment_required BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_ticket_category_estimates CHECK (
        (assessment_required = TRUE AND estimate_min_hours IS NULL AND estimate_max_hours IS NULL)
        OR
        (assessment_required = FALSE AND estimate_min_hours > 0
         AND estimate_max_hours >= estimate_min_hours)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE ticket_priority_factors (
    priority VARCHAR(20) PRIMARY KEY,
    estimate_factor DECIMAL(4,2) NOT NULL,
    CONSTRAINT chk_ticket_priority_factor CHECK (estimate_factor BETWEEN 0.10 AND 5.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO ticket_categories
    (category_code, estimate_min_hours, estimate_max_hours, assessment_required, is_active)
VALUES
    ('CABIN_DOOR_BROKEN', 8, 16, FALSE, TRUE),
    ('AC_PROBLEM', 4, 8, FALSE, TRUE),
    ('CHAIR_BROKEN', 4, 8, FALSE, TRUE),
    ('ELECTRICAL_PROBLEMS', 2, 8, FALSE, TRUE),
    ('COMPUTER_LAPTOP_ISSUES', 2, 6, FALSE, TRUE),
    ('INTERNET_NETWORK_ISSUES', 1, 4, FALSE, TRUE),
    ('LIGHTING_PROBLEMS', 2, 8, FALSE, TRUE),
    ('PLUMBING_PROBLEMS', 4, 8, FALSE, TRUE),
    ('FURNITURE_ISSUES', 8, 16, FALSE, TRUE),
    ('OTHER', NULL, NULL, TRUE, TRUE);

INSERT INTO ticket_priority_factors (priority, estimate_factor) VALUES
    ('LOW', 1.50),
    ('MEDIUM', 1.00),
    ('HIGH', 0.75),
    ('CRITICAL', 0.50);
