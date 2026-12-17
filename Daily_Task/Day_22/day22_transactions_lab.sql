-- ============================================================================
-- Day 22: Transactions & Concurrency Lab (Bank Transfer)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS day22_bank;
USE day22_bank;

DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id  INT PRIMARY KEY,
    holder_name VARCHAR(80)    NOT NULL,
    balance     DECIMAL(12, 2) NOT NULL CHECK (balance >= 0)
);

INSERT INTO accounts VALUES
(1, 'Aarav', 10000.00),
(2, 'Meera',  5000.00);

SELECT * FROM accounts;

-- ----------------------------------------------------------------------------
-- 1. Successful Transfer (COMMIT)
-- ----------------------------------------------------------------------------
START TRANSACTION;

UPDATE accounts SET balance = balance - 2000.00 WHERE account_id = 1;
UPDATE accounts SET balance = balance + 2000.00 WHERE account_id = 2;

COMMIT; -- Both updates saved atomically (Aarav: 8000, Meera: 7000)
SELECT * FROM accounts;

-- ----------------------------------------------------------------------------
-- 2. Forced Failure with SAVEPOINT & ROLLBACK
-- ----------------------------------------------------------------------------
START TRANSACTION;

UPDATE accounts SET balance = balance - 1000.00 WHERE account_id = 1;
SAVEPOINT after_debit;

-- Simulated error / invalid credit (e.g. wrong account or app crash)
UPDATE accounts SET balance = balance + 1000.00 WHERE account_id = 999; -- 0 rows affected

-- Rollback entire transaction so Aarav is NOT debited
ROLLBACK;
SELECT * FROM accounts; -- Still Aarav: 8000, Meera: 7000

-- ----------------------------------------------------------------------------
-- 3. Two-Session Lost Update Demo & Fix (Run in 2 MySQL Workbench / CLI tabs)
-- ----------------------------------------------------------------------------
-- [PROBLEM: Lost Update without FOR UPDATE]
--   Session A: START TRANSACTION; SELECT balance FROM accounts WHERE account_id = 1; -- reads 8000
--   Session B: START TRANSACTION; SELECT balance FROM accounts WHERE account_id = 1; -- reads 8000
--   Session A: UPDATE accounts SET balance = 8000 - 500 WHERE account_id = 1; COMMIT; -- writes 7500
--   Session B: UPDATE accounts SET balance = 8000 - 300 WHERE account_id = 1; COMMIT; -- overwrites with 7700! (500 lost)
--
-- [FIX: Pessimistic Lock with SELECT ... FOR UPDATE]
--   Session A: START TRANSACTION;
--              SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE; -- locks row
--   Session B: START TRANSACTION;
--              SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE; -- WAITS until A commits
--   Session A: UPDATE accounts SET balance = balance - 500 WHERE account_id = 1; COMMIT; -- 7500
--   Session B: (unblocks, reads 7500) UPDATE accounts SET balance = balance - 300 WHERE account_id = 1; COMMIT; -- 7200
