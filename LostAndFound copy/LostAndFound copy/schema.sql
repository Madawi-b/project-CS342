-- Campus Lost-and-Found Management System
-- Database: MySQL 8.0.16+
-- Run this script in MySQL Workbench.
-- It creates the database, four required tables, sample categories, indexes and triggers.

CREATE DATABASE IF NOT EXISTS campus_lost_found
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_lost_found;

-- 1) Students and system users
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('Student', 'Admin') NOT NULL DEFAULT 'Student',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2) Categories used to classify reported items
CREATE TABLE IF NOT EXISTS item_categories (
    category_id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NULL
) ENGINE=InnoDB;

-- 3) Lost and found reports
CREATE TABLE IF NOT EXISTS items (
    item_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    report_type ENUM('Lost', 'Found') NOT NULL,
    category_id INT UNSIGNED NOT NULL,
    location VARCHAR(180) NOT NULL,
    item_date DATE NOT NULL,
    status ENUM('Open', 'Returned', 'Closed') NOT NULL DEFAULT 'Open',
    reported_by BIGINT UNSIGNED NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_items_category
        FOREIGN KEY (category_id) REFERENCES item_categories(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_items_reporter
        FOREIGN KEY (reported_by) REFERENCES students(student_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    INDEX idx_items_search (report_type, status, category_id),
    INDEX idx_items_location (location),
    INDEX idx_items_date (item_date)
) ENGINE=InnoDB;

-- 4) Ownership claims submitted for found items
CREATE TABLE IF NOT EXISTS claims (
    claim_id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    claim_details TEXT NOT NULL,
    status ENUM('Pending', 'Approved', 'Rejected') NOT NULL DEFAULT 'Pending',
    reviewed_by BIGINT UNSIGNED NULL,
    reviewed_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- A value exists only for Pending claims. The unique index therefore
    -- prevents the same student having two pending claims for the same item.
    pending_student_id BIGINT UNSIGNED
        GENERATED ALWAYS AS (
            CASE WHEN status = 'Pending' THEN student_id ELSE NULL END
        ) STORED,

    CONSTRAINT fk_claims_item
        FOREIGN KEY (item_id) REFERENCES items(item_id)
        ON UPDATE CASCADE ON DELETE CASCADE,

    -- FIX (Error 3104): student_id is the base column of the STORED generated
    -- column above, so MySQL does not allow CASCADE / SET NULL here.
    CONSTRAINT fk_claims_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,

    CONSTRAINT fk_claims_reviewer
        FOREIGN KEY (reviewed_by) REFERENCES students(student_id)
        ON UPDATE CASCADE ON DELETE SET NULL,

    CONSTRAINT uq_one_pending_claim
        UNIQUE (item_id, pending_student_id),

    INDEX idx_claims_student_status (student_id, status),
    INDEX idx_claims_status (status)
) ENGINE=InnoDB;

-- Starter categories. INSERT IGNORE keeps the script safe to run again.
INSERT IGNORE INTO item_categories (category_name, description) VALUES
('Electronics', 'Phones, laptops, chargers and other electronic devices'),
('Books & Stationery', 'Books, notebooks, pens and study supplies'),
('Bags', 'Backpacks, handbags and wallets'),
('Clothing', 'Clothes, shoes and accessories'),
('Keys', 'Keys and keychains'),
('Other', 'Items that do not fit another category');

-- Trigger: claims can only be submitted for open Found items.
DROP TRIGGER IF EXISTS trg_claims_before_insert;
DELIMITER $$
CREATE TRIGGER trg_claims_before_insert
BEFORE INSERT ON claims
FOR EACH ROW
BEGIN
    DECLARE v_type VARCHAR(10);
    DECLARE v_status VARCHAR(10);

    SELECT report_type, status
      INTO v_type, v_status
      FROM items
     WHERE item_id = NEW.item_id;

    IF v_type <> 'Found' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Claims can only be submitted for found items.';
    END IF;

    IF v_status = 'Returned' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'This item has already been returned.';
    END IF;

    IF v_status = 'Closed' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Claims cannot be submitted for closed items.';
    END IF;
END$$
DELIMITER ;

-- Trigger: a claim cannot be approved if its item is no longer open.
DROP TRIGGER IF EXISTS trg_claims_before_update;
DELIMITER $$
CREATE TRIGGER trg_claims_before_update
BEFORE UPDATE ON claims
FOR EACH ROW
BEGIN
    DECLARE v_type VARCHAR(10);
    DECLARE v_status VARCHAR(10);

    IF NEW.status = 'Approved' AND OLD.status <> 'Approved' THEN
        SELECT report_type, status
          INTO v_type, v_status
          FROM items
         WHERE item_id = NEW.item_id;

        IF v_type <> 'Found' OR v_status <> 'Open' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Only claims for open found items can be approved.';
        END IF;

        SET NEW.reviewed_at = CURRENT_TIMESTAMP;
    END IF;

    IF NEW.status IN ('Rejected') AND OLD.status <> NEW.status THEN
        SET NEW.reviewed_at = CURRENT_TIMESTAMP;
    END IF;
END$$
DELIMITER ;

-- Trigger: approving a claim marks its item as Returned automatically.
DROP TRIGGER IF EXISTS trg_claims_after_approval;
DELIMITER $$
CREATE TRIGGER trg_claims_after_approval
AFTER UPDATE ON claims
FOR EACH ROW
BEGIN
    IF NEW.status = 'Approved' AND OLD.status <> 'Approved' THEN
        UPDATE items
           SET status = 'Returned'
         WHERE item_id = NEW.item_id;
    END IF;
END$$
DELIMITER ;

-- Trigger: prevent an item being marked Returned unless an approved claim exists.
-- The approval trigger above first changes the claim, then changes the item.
DROP TRIGGER IF EXISTS trg_items_before_update;
DELIMITER $$
CREATE TRIGGER trg_items_before_update
BEFORE UPDATE ON items
FOR EACH ROW
BEGIN
    IF NEW.status = 'Returned' AND OLD.status <> 'Returned' THEN
        IF NOT EXISTS (
            SELECT 1
              FROM claims
             WHERE item_id = OLD.item_id
               AND status = 'Approved'
        ) THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'An item can be returned only after a claim is approved.';
        END IF;
    END IF;
END$$
DELIMITER ;

-- Useful queries for the Java application:
-- All open reports:
-- SELECT i.*, c.category_name, s.full_name
-- FROM items i
-- JOIN item_categories c ON c.category_id = i.category_id
-- JOIN students s ON s.student_id = i.reported_by
-- WHERE i.status = 'Open'
-- ORDER BY i.created_at DESC;

-- Search/filter by keyword and category:
-- SELECT i.*, c.category_name
-- FROM items i
-- JOIN item_categories c ON c.category_id = i.category_id
-- WHERE i.status = 'Open'
--   AND (i.title LIKE CONCAT('%', ?, '%') OR i.description LIKE CONCAT('%', ?, '%'))
--   AND (? IS NULL OR i.category_id = ?);

-- Student claim history:
-- SELECT cl.*, i.title
-- FROM claims cl
-- JOIN items i ON i.item_id = cl.item_id
-- WHERE cl.student_id = ?
-- ORDER BY cl.created_at DESC;

-- Admin pending claims:
-- SELECT cl.*, i.title, s.full_name
-- FROM claims cl
-- JOIN items i ON i.item_id = cl.item_id
-- JOIN students s ON s.student_id = cl.student_id
-- WHERE cl.status = 'Pending'
-- ORDER BY cl.created_at ASC;

-- Approve a claim (run from Java with PreparedStatement):
-- UPDATE claims
-- SET status = 'Approved', reviewed_by = ?
-- WHERE claim_id = ? AND status = 'Pending';
-- The trigger automatically marks the related item as Returned.
