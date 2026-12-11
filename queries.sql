-- Query 1: pending transfers that have been waiting for more than one hour.
SELECT t.id, c.full_name AS customer_name, r.full_name AS recipient_name,
       t.amount, t.fee, t.total_amount, t.created_at
FROM transfers t
JOIN customers c ON c.id = t.customer_id
JOIN recipients r ON r.id = t.recipient_id
WHERE t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
ORDER BY t.created_at;

-- Query 2: monthly transfer amounts and fees grouped by customer.
SELECT c.id, c.full_name,
       COALESCE(SUM(t.amount), 0.00) AS total_amount,
       COALESCE(SUM(t.fee), 0.00) AS total_fees
FROM customers c
LEFT JOIN transfers t
       ON t.customer_id = c.id
      AND t.created_at >= date_trunc('month', CURRENT_DATE)
      AND t.created_at < date_trunc('month', CURRENT_DATE) + INTERVAL '1 month'
GROUP BY c.id, c.full_name
ORDER BY total_amount DESC;

-- Query 3: customers who have not sent any transfers.
SELECT c.id, c.full_name, c.email
FROM customers c
WHERE NOT EXISTS (
    SELECT 1 FROM transfers t WHERE t.customer_id = c.id
)
ORDER BY c.id;
