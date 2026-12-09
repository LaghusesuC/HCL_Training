-- ============================================================================
-- Day 20: Joins & Aggregations Lab (E-Commerce Sample DB)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS day20_ecommerce;
USE day20_ecommerce;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS staff;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    full_name   VARCHAR(80) NOT NULL,
    phone       VARCHAR(20)
);

CREATE TABLE suppliers (
    supplier_id   INT PRIMARY KEY,
    supplier_name VARCHAR(80) NOT NULL
);

CREATE TABLE products (
    product_id   INT PRIMARY KEY,
    product_name VARCHAR(80) NOT NULL,
    category     VARCHAR(50) NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,
    supplier_id  INT,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

CREATE TABLE orders (
    order_id    INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date  DATE NOT NULL,
    status      VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id    INT PRIMARY KEY,
    order_id   INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE staff (
    staff_id   INT PRIMARY KEY,
    staff_name VARCHAR(80) NOT NULL,
    manager_id INT
);

-- Sample Data
INSERT INTO customers VALUES
(1, 'Aarav Sharma',  '9876543210'),
(2, 'Meera Nair',    NULL),
(3, 'Rohan Verma',   '9123456780'),
(4, 'Diya Patel',    NULL); -- No orders

INSERT INTO suppliers VALUES
(10, 'TechSource Ltd'),
(20, 'HomeCraft Co'),
(30, 'Unused Imports'); -- No products

INSERT INTO products VALUES
(101, 'Laptop',        'Electronics', 1200.00, 10),
(102, 'Mouse',         'Electronics',   25.00, 10),
(103, 'Office Chair',  'Furniture',    300.00, 20),
(104, 'Standing Desk', 'Furniture',    650.00, 20),
(105, 'Custom Mug',    'Accessories',   15.00, NULL); -- No supplier

INSERT INTO orders VALUES
(1001, 1, '2026-12-01', 'COMPLETED'),
(1002, 2, '2026-12-02', 'COMPLETED'),
(1003, 1, '2026-12-03', 'PENDING'),
(1004, 3, '2026-12-04', 'COMPLETED');

INSERT INTO order_items VALUES
(1, 1001, 101, 1),
(2, 1001, 102, 2),
(3, 1002, 104, 1),
(4, 1003, 103, 1),
(5, 1004, 103, 2),
(6, 1004, 105, 3);

INSERT INTO staff VALUES
(1, 'Vikram (VP)',     NULL),
(2, 'Ananya (Lead)',   1),
(3, 'Kabir (Dev)',     2),
(4, 'Sneha (Analyst)', 2);

-- ============================================================================
-- 10 Reporting Questions
-- ============================================================================

-- Q1 (INNER JOIN): Orders with customer names
SELECT o.order_id, c.full_name, o.order_date, o.status
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id;

-- Q2 (LEFT JOIN + IS NULL): Customers with no orders
SELECT c.customer_id, c.full_name
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;

-- Q3 (RIGHT JOIN): All suppliers and their products (including suppliers with no products)
SELECT s.supplier_name, p.product_name
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id;

-- Q4 (FULL OUTER JOIN emulated via UNION): Full list of products and suppliers
SELECT p.product_name, s.supplier_name
FROM products p
LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id
UNION
SELECT p.product_name, s.supplier_name
FROM products p
RIGHT JOIN suppliers s ON p.supplier_id = s.supplier_id;

-- Q5 (SELF JOIN): Employee-Manager pairs
SELECT e.staff_name AS employee, COALESCE(m.staff_name, 'None (Top Level)') AS manager
FROM staff e
LEFT JOIN staff m ON e.manager_id = m.staff_id;

-- Q6 (GROUP BY + SUM): Total revenue per category
SELECT p.category, SUM(oi.quantity * p.price) AS total_revenue
FROM order_items oi
JOIN products p ON oi.product_id = p.product_id
GROUP BY p.category
ORDER BY total_revenue DESC;

-- Q7 (GROUP BY + HAVING): Categories with average line-item value > 500
SELECT p.category, AVG(oi.quantity * p.price) AS avg_item_value
FROM order_items oi
JOIN products p ON oi.product_id = p.product_id
GROUP BY p.category
HAVING AVG(oi.quantity * p.price) > 500.00;

-- Q8 (COUNT(*) vs COUNT(col)): Total customers vs customers with phone numbers
SELECT COUNT(*) AS total_customers, COUNT(phone) AS customers_with_phone
FROM customers;

-- Q9 (WHERE vs HAVING): Completed orders grouped by customer with total spend > 600
SELECT c.full_name, SUM(oi.quantity * p.price) AS completed_spend
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON oi.product_id = p.product_id
WHERE o.status = 'COMPLETED'
GROUP BY c.customer_id, c.full_name
HAVING SUM(oi.quantity * p.price) > 600.00;

-- Q10 (Top customers by total spend): Multi-table join + ORDER BY + LIMIT
SELECT c.full_name, COUNT(DISTINCT o.order_id) AS order_count, SUM(oi.quantity * p.price) AS total_spend
FROM customers c
JOIN orders o ON c.customer_id = o.customer_id
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON oi.product_id = p.product_id
GROUP BY c.customer_id, c.full_name
ORDER BY total_spend DESC
LIMIT 3;
