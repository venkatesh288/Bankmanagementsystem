-- ABC Bank monthly loan EMI and repayment migration.
-- Run ONCE in TiDB SQL Editor after selecting bankdb.
-- Existing loan applications and repayment-independent data are preserved.
USE bankdb;

ALTER TABLE loan
    ADD COLUMN interest_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN tenure_months INT NOT NULL DEFAULT 0,
    ADD COLUMN emi_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN outstanding_balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN next_due_date DATE NULL,
    ADD COLUMN approved_at TIMESTAMP NULL;

CREATE TABLE loan_repayments (
    repayment_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    loan_id BIGINT UNSIGNED NOT NULL,
    customer_email VARCHAR(254) NOT NULL,
    emi_number INT NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    principal_paid DECIMAL(15,2) NOT NULL,
    interest_paid DECIMAL(15,2) NOT NULL,
    remaining_balance DECIMAL(15,2) NOT NULL,
    due_date DATE NOT NULL,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (repayment_id),
    UNIQUE KEY uq_loan_emi_number (loan_id, emi_number),
    KEY idx_loan_repayments_customer (customer_email, paid_at),
    CONSTRAINT fk_repayments_loan FOREIGN KEY (loan_id)
        REFERENCES loan(loan_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_repayments_customer FOREIGN KEY (customer_email)
        REFERENCES customer(email) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_repayment_amount CHECK (amount > 0),
    CONSTRAINT chk_repayment_principal CHECK (principal_paid >= 0),
    CONSTRAINT chk_repayment_interest CHECK (interest_paid >= 0),
    CONSTRAINT chk_repayment_balance CHECK (remaining_balance >= 0)
) ENGINE=InnoDB;

-- Verification
DESCRIBE loan;
DESCRIBE loan_repayments;
