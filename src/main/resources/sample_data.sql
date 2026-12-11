-- Small repeatable seed dataset for local testing and the demo page.
INSERT INTO customers (id, full_name, email) VALUES
(1, 'Tariro Moyo', 'tariro@example.com'),
(2, 'Brian Dube', 'brian@example.com'),
(3, 'Rudo Ncube', 'rudo@example.com'),
(4, 'Nyasha Chikowore', 'nyasha@example.com')
ON CONFLICT (id) DO NOTHING;

INSERT INTO recipients (id, customer_id, full_name, phone) VALUES
(1, 1, 'Kundai Moyo', '+263771000001'),
(2, 1, 'Tendai Moyo', '+263771000002'),
(3, 2, 'Simba Dube', '+263772000001'),
(4, 3, 'Anesu Ncube', '+263773000001')
ON CONFLICT (id) DO NOTHING;

INSERT INTO transfers (id, customer_id, recipient_id, amount, fee, total_amount, status, created_at) VALUES
(1, 1, 1, 50.00, 2.00, 52.00, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 hours'),
(2, 1, 2, 100.00, 3.00, 103.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '5 days'),
(3, 2, 3, 200.00, 6.00, 206.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '3 days'),
(4, 2, 3, 75.00, 2.25, 77.25, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '30 minutes'),
(5, 3, 4, 20.00, 2.00, 22.00, 'CANCELLED', CURRENT_TIMESTAMP - INTERVAL '1 day'),
(6, 1, 1, 500.00, 15.00, 515.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '10 days'),
(7, 2, 3, 1000.00, 30.00, 1030.00, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '90 minutes'),
(8, 3, 4, 66.67, 2.00, 68.67, 'PAID', CURRENT_TIMESTAMP - INTERVAL '2 days'),
(9, 1, 2, 10.00, 2.00, 12.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '4 days'),
(10, 2, 3, 150.00, 4.50, 154.50, 'CANCELLED', CURRENT_TIMESTAMP - INTERVAL '6 days')
ON CONFLICT (id) DO NOTHING;

-- Keep generated IDs above the seeded IDs for future inserts.
SELECT setval(pg_get_serial_sequence('customers', 'id'), (SELECT MAX(id) FROM customers));
SELECT setval(pg_get_serial_sequence('recipients', 'id'), (SELECT MAX(id) FROM recipients));
SELECT setval(pg_get_serial_sequence('transfers', 'id'), (SELECT MAX(id) FROM transfers));
