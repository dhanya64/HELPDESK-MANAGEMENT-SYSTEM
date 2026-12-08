-- =============================================================================
-- TechNova Solutions Pvt. Ltd. - HelpDesk Management System
-- Database Schema Script (MySQL 8.4 Compatible)
-- Target Database: technova_helpdesk
-- =============================================================================

CREATE DATABASE IF NOT EXISTS technova_helpdesk
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE technova_helpdesk;

-- =============================================================================
-- 1. Table: departments
-- =============================================================================
CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. Table: users
-- =============================================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'EMPLOYEE',
    phone VARCHAR(20) NULL,
    department_id INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    preferred_language VARCHAR(10) NOT NULL DEFAULT 'en',
    CONSTRAINT fk_users_department
        FOREIGN KEY (department_id)
        REFERENCES departments(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_role ON users (role);
CREATE INDEX idx_users_department_id ON users (department_id);

-- =============================================================================
-- 3. Table: tickets
-- =============================================================================
CREATE TABLE IF NOT EXISTS tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    assigned_engineer_id BIGINT NULL,
    subject VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    location VARCHAR(120) NULL,
    other_category_description VARCHAR(500) NULL,
    estimated_min_hours DECIMAL(8,2) NULL,
    estimated_max_hours DECIMAL(8,2) NULL,
    expected_resolution_at DATETIME NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    closed_at TIMESTAMP NULL,
    CONSTRAINT fk_tickets_customer
        FOREIGN KEY (customer_id)
        REFERENCES users(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_tickets_assigned_engineer
        FOREIGN KEY (assigned_engineer_id)
        REFERENCES users(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_tickets_customer_id ON tickets (customer_id);
CREATE INDEX idx_tickets_assigned_engineer_id ON tickets (assigned_engineer_id);
CREATE INDEX idx_tickets_status ON tickets (status);
CREATE INDEX idx_tickets_priority ON tickets (priority);
CREATE INDEX idx_tickets_category ON tickets (category);
CREATE INDEX idx_tickets_created_at ON tickets (created_at);

CREATE TABLE IF NOT EXISTS ticket_categories (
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

CREATE TABLE IF NOT EXISTS ticket_priority_factors (
    priority VARCHAR(20) PRIMARY KEY,
    estimate_factor DECIMAL(4,2) NOT NULL,
    CONSTRAINT chk_ticket_priority_factor CHECK (estimate_factor BETWEEN 0.10 AND 5.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. Table: ticket_comments
-- =============================================================================
CREATE TABLE IF NOT EXISTS ticket_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    comment TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ticket_comments_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_ticket_comments_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_ticket_comments_ticket_id ON ticket_comments (ticket_id);
CREATE INDEX idx_ticket_comments_user_id ON ticket_comments (user_id);

-- =============================================================================
-- 5. Table: notifications
-- =============================================================================
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    message VARCHAR(500) NOT NULL,
    type VARCHAR(50) NOT NULL DEFAULT 'INFO',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_notifications_user_is_read ON notifications (user_id, is_read);

-- =============================================================================
-- 6. Table: feedback
-- =============================================================================
CREATE TABLE IF NOT EXISTS feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comments TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_feedback_rating CHECK (rating >= 1 AND rating <= 5),
    CONSTRAINT fk_feedback_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_feedback_customer
        FOREIGN KEY (customer_id)
        REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_feedback_customer_id ON feedback (customer_id);
CREATE INDEX idx_feedback_rating ON feedback (rating);

-- =============================================================================
-- 7. Table: faq
-- =============================================================================
CREATE TABLE IF NOT EXISTS faq (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question VARCHAR(500) NOT NULL,
    answer TEXT NOT NULL,
    category VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_faq_category_language ON faq (category, language);

-- =============================================================================
-- Safe Initial Seed Data (Departments & FAQs only - No sensitive data)
-- =============================================================================
INSERT INTO departments (name, description) VALUES
('Technical Support', 'Hardware, operating system, and software application support'),
('Network & Infrastructure', 'Network access, VPN, firewalls, and server connectivity'),
('Billing & Accounts', 'Invoicing, subscription renewals, and payments'),
('Customer Success', 'Account assistance and client onboarding queries'),
('Human Resources', 'Internal employee services and HR requests')
ON DUPLICATE KEY UPDATE description = VALUES(description);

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
    ('OTHER', NULL, NULL, TRUE, TRUE)
ON DUPLICATE KEY UPDATE category_code = VALUES(category_code);

INSERT INTO ticket_priority_factors (priority, estimate_factor) VALUES
    ('LOW', 1.50),
    ('MEDIUM', 1.00),
    ('HIGH', 0.75),
    ('CRITICAL', 0.50)
ON DUPLICATE KEY UPDATE priority = VALUES(priority);

INSERT INTO faq (question, answer, category, language) VALUES
('How do I submit a new support ticket?', 'Navigate to the "Create Ticket" portal, select the issue category, set the priority level, and submit detailed issue notes.', 'Support', 'en'),
('What are the standard support operating hours?', 'TechNova Solutions HelpDesk provides 24/7 coverage for Critical incidents and 9:00 AM to 6:00 PM IST support for standard inquiries.', 'General', 'en'),
('How can I track the progress of my ticket?', 'You can view real-time updates and status changes (OPEN, IN_PROGRESS, RESOLVED, CLOSED) directly on the tickets dashboard.', 'Tickets', 'en'),
('How do I provide feedback on a resolved ticket?', 'Once your ticket is marked RESOLVED, a rating prompt (1 to 5 stars) and comment field will become available on the ticket summary page.', 'Feedback', 'en'),
('How can I update my profile contact information?', 'Go to the Profile section to update your registered phone number and department preferences.', 'Account', 'en')
ON DUPLICATE KEY UPDATE answer = VALUES(answer);
