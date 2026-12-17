-- ============================================================================
-- Day 23: Validating AI-Generated SQL Reports (using day20_ecommerce)
-- ============================================================================
USE day20_ecommerce;

-- Report 1: Customers with no orders
-- AI Error: Used INNER JOIN (always returns 0 rows when checking o.order_id IS NULL)
-- Corrected:
SELECT c.customer_id, c.full_name
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;

-- Report 2: Order count & revenue per customer
-- AI Error: Selected c.full_name without including it in GROUP BY
-- Corrected:
SELECT c.customer_id, c.full_name, COUNT(DISTINCT o.order_id) AS order_count,
       COALESCE(SUM(oi.quantity * p.price), 0) AS total_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
LEFT JOIN products p ON oi.product_id = p.product_id
GROUP BY c.customer_id, c.full_name;

-- Report 3: Categories with total revenue > 500
-- AI Error: Used WHERE SUM(oi.quantity * p.price) > 500 (invalid SQL)
-- Corrected:
SELECT p.category, SUM(oi.quantity * p.price) AS revenue
FROM order_items oi
JOIN products p ON oi.product_id = p.product_id
GROUP BY p.category
HAVING SUM(oi.quantity * p.price) > 500;
