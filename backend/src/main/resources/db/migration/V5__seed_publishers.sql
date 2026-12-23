-- V5__seed_publishers.sql
-- Seed publishers, default store policy, demo accounts, coupons, and initial review

INSERT INTO publishers (id, name, slug, website, country) VALUES
('40000000-0000-0000-0000-000000000001', 'ABC Publishers', 'abc-publishers', 'https://abcpublishers.example.com', 'India'),
('40000000-0000-0000-0000-000000000002', 'Horizon Press', 'horizon-press', 'https://horizonpress.example.com', 'United Kingdom'),
('40000000-0000-0000-0000-000000000003', 'Stellar Reads', 'stellar-reads', 'https://stellarreads.example.com', 'United States');

UPDATE books SET publisher_id = '40000000-0000-0000-0000-000000000001'
WHERE id IN (
    '20000000-0000-0000-0000-000000000001',
    '20000000-0000-0000-0000-000000000002',
    '20000000-0000-0000-0000-000000000003',
    '20000000-0000-0000-0000-000000000007',
    '20000000-0000-0000-0000-000000000012'
);

UPDATE books SET publisher_id = '40000000-0000-0000-0000-000000000002'
WHERE id IN (
    '20000000-0000-0000-0000-000000000004',
    '20000000-0000-0000-0000-000000000005',
    '20000000-0000-0000-0000-000000000008',
    '20000000-0000-0000-0000-000000000010'
);

UPDATE books SET publisher_id = '40000000-0000-0000-0000-000000000003'
WHERE id IN (
    '20000000-0000-0000-0000-000000000006',
    '20000000-0000-0000-0000-000000000009',
    '20000000-0000-0000-0000-000000000011'
);

INSERT INTO stores (id, code, name, currency, tax_rate, default_shipping_fee, free_delivery_threshold, cancellation_window_hours) VALUES
('50000000-0000-0000-0000-000000000001', 'BOOKWORM_IN', 'Book Worm India Store', 'INR', 0.1200, 0.00, 0.00, 48);

-- Demo Users (BCrypt hash for 'Password@123')
INSERT INTO users (id, first_name, last_name, email, phone, password_hash, role, gift_points, is_active) VALUES
('60000000-0000-0000-0000-000000000001', 'John', 'Smith', 'john.smith@bookworm.com', '+919876543210', '$2a$10$5wmE8ojecDutjbAlLgfNm.WG0YWIBbzEVga9cyIKCJjv6/Acec7bC', 'CUSTOMER', 250, TRUE),
('60000000-0000-0000-0000-000000000002', 'Admin', 'BookWorm', 'admin@bookworm.com', '+919800000001', '$2a$10$5wmE8ojecDutjbAlLgfNm.WG0YWIBbzEVga9cyIKCJjv6/Acec7bC', 'ADMIN', 500, TRUE);

INSERT INTO user_addresses (id, user_id, first_name, last_name, email, phone, address_line, city, state, pin_code, country, is_default) VALUES
('61000000-0000-0000-0000-000000000001', '60000000-0000-0000-0000-000000000001', 'John', 'Smith', 'john.smith@bookworm.com', '+919876543210', '42 Residency Road, Indiranagar', 'Bengaluru', 'Karnataka', '560038', 'India', TRUE);

INSERT INTO coupons (id, code, description, discount_type, discount_value, min_order_amount, max_discount_amount, valid_from, valid_until, max_usage, usage_count, is_active) VALUES
('70000000-0000-0000-0000-000000000001', 'BOOK100', 'Flat Rs. 100 off on orders above Rs. 300', 'FIXED', 100.00, 300.00, 100.00, '2025-01-01 00:00:00+00', '2028-12-31 23:59:59+00', 1000, 0, TRUE),
('70000000-0000-0000-0000-000000000002', 'WELCOME10', '10% off up to Rs. 150', 'PERCENTAGE', 10.00, 100.00, 150.00, '2025-01-01 00:00:00+00', '2028-12-31 23:59:59+00', 1000, 0, TRUE);

INSERT INTO reviews (id, book_id, user_id, reviewer_name, rating, comment) VALUES
('80000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000007', '60000000-0000-0000-0000-000000000001', 'John Smith', 5, 'Clear, calm, and actionable strategies for simplifying daily routines and focusing on what matters.');
