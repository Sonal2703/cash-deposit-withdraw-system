-- Insert sample accounts
INSERT IGNORE INTO accounts (account_id, account_number, account_holder_name, balance, created_at, updated_at) VALUES
(1, 'ACC001', 'John Doe', 5000.00, NOW(), NOW()),
(2, 'ACC002', 'Jane Smith', 7500.50, NOW(), NOW()),
(3, 'ACC003', 'Robert Johnson', 3200.75, NOW(), NOW()),
(4, 'ACC004', 'Emily Williams', 9999.99, NOW(), NOW()),
(5, 'ACC005', 'Michael Brown', 1500.00, NOW(), NOW());
