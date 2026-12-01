USE library_management_system;

INSERT INTO books (isbn, title, author, publisher, category, publication_year, quantity, available_quantity, shelf_number)
VALUES
('9780132350884', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 'Software', 2008, 4, 4, 'A-01'),
('9781476746586', 'The Library Book', 'Susan Orlean', 'Simon & Schuster', 'Non-fiction', 2018, 2, 2, 'B-04')
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO members (full_name, email, phone, address)
VALUES
('Alex Morgan', 'alex.morgan@example.test', '+1-555-0101', '100 Main Street'),
('Sam Taylor', 'sam.taylor@example.test', '+1-555-0102', '200 Oak Avenue')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);
