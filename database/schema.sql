-- Initial schema for the Bank Management System.
-- Run this in a NEW cloud MySQL database named bankdb.
-- This creates empty tables; it does not restore any previous customer data.

CREATE DATABASE IF NOT EXISTS bankdb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE bankdb;

CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    aadhar VARCHAR(20) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    account_type VARCHAR(40) NOT NULL,
    deposit DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uq_customer_mobile (mobile),
    UNIQUE KEY uq_customer_aadhar (aadhar),
    UNIQUE KEY uq_customer_email (email),
    CONSTRAINT chk_customer_deposit CHECK (deposit >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_email VARCHAR(254) NOT NULL,
    transaction_type VARCHAR(40) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    current_balance DECIMAL(15,2) NOT NULL,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (transaction_id),
    KEY idx_transactions_customer_date (customer_email, transaction_date),
    CONSTRAINT fk_transactions_customer
      FOREIGN KEY (customer_email) REFERENCES customer(email)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_transaction_amount CHECK (amount > 0),
    CONSTRAINT chk_transaction_balance CHECK (current_balance >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS loan (
    loan_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    customer_email VARCHAR(254) NOT NULL,
    mobile VARCHAR(20) NOT NULL,
    loan_type VARCHAR(80) NOT NULL,
    loan_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Pending',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (loan_id),
    KEY idx_loan_customer (customer_email),
    CONSTRAINT fk_loan_customer
      FOREIGN KEY (customer_email) REFERENCES customer(email)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_loan_amount CHECK (loan_amount > 0)
) ENGINE=InnoDB;
