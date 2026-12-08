INSERT INTO licenses (license_number, athlete_name, expiration_date) VALUES
('LIC-1001', 'Ahmed Ben Salah', '2027-12-31'),
('LIC-1002', 'Sarra Trabelsi', '2027-08-31'),
('EXPIRED-2001', 'Youssef Gharbi', '2025-06-30'),
('EXPIRED-2002', 'Mariem Jlassi', '2024-12-31')
ON CONFLICT (license_number) DO NOTHING;
