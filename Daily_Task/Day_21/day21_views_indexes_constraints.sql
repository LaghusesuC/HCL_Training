-- ============================================================================
-- Day 21: Views, Indexing & Constraints Lab (on day20_ecommerce)
-- ============================================================================

USE day20_ecommerce;

-- ----------------------------------------------------------------------------
-- 1. Add Constraints (UNIQUE, CHECK, DEFAULT, FK with CASCADE / SET NULL / RESTRICT)
-- ----------------------------------------------------------------------------

-- UNIQUE constraint on customers.phone
ALTER TABLE customers
    ADD CONSTRAINT uq_customers_phone UNIQUE (phone);

-- CHECK constraints on products.price and order_items.quantity
ALTER TABLE products
    ADD CONSTRAINT chk_products_price CHECK (price > 0);

ALTER TABLE order_items
    ADD CONSTRAINT chk_order_items_qty CHECK (quantity > 0);

-- DEFAULT on orders.status
ALTER TABLE orders
    MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

-- Recreate FKs with explicit ON DELETE behaviors
ALTER TABLE orders DROP FOREIGN KEY orders_ibfk_1;
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_customer
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
    ON DELETE RESTRICT;

ALTER TABLE order_items DROP FOREIGN KEY order_items_ibfk_1;
ALTER TABLE order_items
    ADD CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE;

ALTER TABLE products DROP FOREIGN KEY products_ibfk_1;
ALTER TABLE products
    ADD CONSTRAINT fk_products_supplier
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
    ON DELETE SET NULL;

-- ----------------------------------------------------------------------------
-- 2. Prove Constraints Reject Bad Data (Run individually to observe errors)
-- ----------------------------------------------------------------------------
-- Test UNIQUE:   INSERT INTO customers VALUES (99, 'Dup Phone', '9876543210');  -- Duplicate entry error
-- Test CHECK:    INSERT INTO products VALUES (999, 'Bad Item', 'Misc', -10.00, 10); -- Check constraint violated
-- Test NOT NULL: INSERT INTO customers VALUES (98, NULL, '9000000000');          -- Column 'full_name' cannot be null
-- Test RESTRICT: DELETE FROM customers WHERE customer_id = 1;                    -- Cannot delete parent row (has orders)

-- ----------------------------------------------------------------------------
-- 3. Composite Index & EXPLAIN Before / After
-- ----------------------------------------------------------------------------
-- Before index (type = ref on FK or ALL/filter)
EXPLAIN SELECT order_id, order_date, status
FROM orders
WHERE customer_id = 1 AND status = 'COMPLETED';

-- Create composite B-tree index
CREATE INDEX idx_orders_customer_status ON orders (customer_id, status);

-- After index (uses idx_orders_customer_status, key_len covers both columns)
EXPLAIN SELECT order_id, order_date, status
FROM orders
WHERE customer_id = 1 AND status = 'COMPLETED';

-- ----------------------------------------------------------------------------
-- 4. Reporting View (Security + Simplified Reporting)
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW v_customer_order_summary AS
SELECT
    c.full_name AS customer_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    COALESCE(SUM(oi.quantity * p.price), 0.00) AS total_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
LEFT JOIN products p ON oi.product_id = p.product_id
GROUP BY c.customer_id, c.full_name;

-- Query the reporting view
SELECT * FROM v_customer_order_summary ORDER BY total_spend DESC;

-- ----------------------------------------------------------------------------
-- 5. Test Cascading Delete (ON DELETE CASCADE on order_items)
-- ----------------------------------------------------------------------------
START TRANSACTION;

SELECT * FROM order_items WHERE order_id = 1003; -- Before delete: 1 row
DELETE FROM orders WHERE order_id = 1003;
SELECT * FROM order_items WHERE order_id = 1003; -- After delete: 0 rows (cascaded!)

ROLLBACK;
