INSERT INTO device (inventory_code, name, category) VALUES
    ('NB-01', 'ThinkPad T14', 'Notebook'),
    ('NB-02', 'Latitude 5440', 'Notebook'),
    ('AV-01', 'Epson EB-FH52', 'Projektor'),
    ('AV-02', 'Logitech C920', 'Webcam'),
    ('TB-01', 'iPad Air', 'Tablet'),
    ('AU-01', 'Rode Wireless GO', 'Mikrofon');

INSERT INTO loan (device_id, borrower_name, borrowed_on, due_on, returned_on)
SELECT d.id, sample.borrower_name, current_date - sample.borrowed_days_ago,
       current_date + sample.due_offset, current_date - sample.returned_days_ago
FROM (VALUES
    ('NB-01', 'Team Medien', 2, 6, NULL::integer),
    ('AV-01', 'Team Fortbildung', 9, -3, NULL::integer),
    ('TB-01', 'Team Schulung', 24, -18, 18),
    ('AV-02', 'Team Dokumentation', 54, -47, 45)
) AS sample(inventory_code, borrower_name, borrowed_days_ago, due_offset, returned_days_ago)
JOIN device d ON d.inventory_code = sample.inventory_code;
