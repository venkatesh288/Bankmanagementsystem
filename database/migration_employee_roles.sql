-- ABC Bank employee-role migration for the existing bankdb database.
-- Run this ONCE in TiDB SQL Editor after selecting bankdb.
-- This migration preserves existing customer, transactions, and loan rows.
-- Existing customer_id values remain the customer account numbers.

USE bankdb;

-- 1. Employee accounts. emp_id is assigned by the bank administrator.
CREATE TABLE IF NOT EXISTS employees (
    emp_id VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    branch VARCHAR(120) NOT NULL,
    PRIMARY KEY (emp_id)
) ENGINE=InnoDB;

-- 2. Link newly-created customer accounts to the employee who opened them.
-- Existing customer records remain valid; created_by is NULL for old records.
ALTER TABLE customer
    ADD COLUMN created_by VARCHAR(30) NULL,
    ADD COLUMN card_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

ALTER TABLE customer
    ADD KEY idx_customer_created_by (created_by),
    ADD CONSTRAINT fk_customer_created_by
        FOREIGN KEY (created_by) REFERENCES employees(emp_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- 3. Record which employee performed a deposit or withdrawal.
-- Historical transactions remain valid; performed_by is NULL for old rows.
ALTER TABLE transactions
    ADD COLUMN performed_by VARCHAR(30) NULL;

ALTER TABLE transactions
    ADD KEY idx_transactions_performed_by (performed_by),
    ADD CONSTRAINT fk_transactions_performed_by
        FOREIGN KEY (performed_by) REFERENCES employees(emp_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- 4. Store customer service complaints against the existing customer account.
CREATE TABLE IF NOT EXISTS customer_complaints (
    complaint_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_id BIGINT UNSIGNED NOT NULL,
    subject VARCHAR(160) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Open',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (complaint_id),
    KEY idx_complaints_customer_date (customer_id, created_at),
    CONSTRAINT fk_complaints_customer
        FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Verify the migrated objects and columns.
SHOW TABLES;
DESCRIBE employees;
DESCRIBE customer;
DESCRIBE transactions;
DESCRIBE customer_complaints;
