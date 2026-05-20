-- =========================================================
-- V2 — Seed data for local development / demos
-- =========================================================

INSERT INTO books (title, author, isbn, category, total_copies, available_copies, shelf_location, deleted, version, created_at, updated_at) VALUES
  ('Clean Code',            'Robert C. Martin', '978-0132350884', 'Software Engineering', 5, 5, 'A-1', FALSE, 0, NOW(6), NOW(6)),
  ('The Pragmatic Programmer','Andrew Hunt',     '978-0201616224', 'Software Engineering', 3, 3, 'A-2', FALSE, 0, NOW(6), NOW(6)),
  ('Effective Java',         'Joshua Bloch',     '978-0134685991', 'Java',                  4, 4, 'B-1', FALSE, 0, NOW(6), NOW(6)),
  ('Designing Data-Intensive Applications', 'Martin Kleppmann', '978-1449373320', 'Distributed Systems', 2, 2, 'B-2', FALSE, 0, NOW(6), NOW(6)),
  ('Domain-Driven Design',   'Eric Evans',       '978-0321125217', 'Software Architecture', 2, 2, 'C-1', FALSE, 0, NOW(6), NOW(6));

INSERT INTO members (name, email, status, created_at, updated_at) VALUES
  ('Ashu Sharma',   'ashu@example.com',  'ACTIVE',   NOW(6), NOW(6)),
  ('Priya Singh',   'priya@example.com', 'ACTIVE',   NOW(6), NOW(6)),
  ('Rahul Verma',   'rahul@example.com', 'INACTIVE', NOW(6), NOW(6));
