-- Library Book Issuing Management System
-- Import this script in phpMyAdmin, or run:
--   C:\xampp\mysql\bin\mysql.exe -u root < database\library_db.sql

CREATE DATABASE IF NOT EXISTS library_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_db;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'Admin'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS books (
  book_id VARCHAR(20) PRIMARY KEY,
  title VARCHAR(200) NOT NULL,
  author VARCHAR(150) NOT NULL,
  category VARCHAR(100) NOT NULL,
  publisher VARCHAR(150) DEFAULT NULL,
  quantity INT NOT NULL,
  available INT NOT NULL,
  CONSTRAINT chk_book_quantity CHECK (quantity > 0 AND available >= 0 AND available <= quantity)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
  student_id VARCHAR(20) PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  department VARCHAR(100) NOT NULL,
  contact VARCHAR(20) NOT NULL,
  email VARCHAR(150) DEFAULT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS issues (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id VARCHAR(20) NOT NULL,
  book_id VARCHAR(20) NOT NULL,
  issue_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'Issued',
  CONSTRAINT fk_issue_student FOREIGN KEY (student_id) REFERENCES students (student_id),
  CONSTRAINT fk_issue_book FOREIGN KEY (book_id) REFERENCES books (book_id),
  CONSTRAINT chk_issue_status CHECK (status IN ('Issued', 'Returned')),
  INDEX idx_issue_status (status),
  INDEX idx_issue_student (student_id),
  INDEX idx_issue_book (book_id)
) ENGINE=InnoDB;

INSERT INTO users (username, password, full_name, role)
VALUES ('admin', 'admin123', 'Library Administrator', 'Admin')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO books (book_id, title, author, category, publisher, quantity, available) VALUES
  ('BK001', 'The Great Gatsby', 'F. Scott Fitzgerald', 'Fiction', 'Scribner', 5, 5),
  ('BK002', 'Clean Code', 'Robert C. Martin', 'Programming', 'Prentice Hall', 4, 3),
  ('BK003', 'Introduction to Algorithms', 'Thomas H. Cormen', 'Computer Science', 'MIT Press', 3, 3),
  ('BK004', 'To Kill a Mockingbird', 'Harper Lee', 'Fiction', 'J. B. Lippincott', 6, 6),
  ('BK005', 'Database System Concepts', 'Abraham Silberschatz', 'Database', 'McGraw Hill', 4, 4)
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO students (student_id, name, department, contact, email) VALUES
  ('STU001', 'Priya Sharma', 'Computer Science', '9876543210', 'priya.sharma@college.edu'),
  ('STU002', 'Arjun Patel', 'Electronics', '9876501234', 'arjun.patel@college.edu'),
  ('STU003', 'Meera Nair', 'Information Technology', '9123456780', 'meera.nair@college.edu')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- One open issue so availability and history stay consistent on a fresh import.
INSERT INTO issues (student_id, book_id, issue_date, due_date, status)
SELECT 'STU001', 'BK002', CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Issued'
WHERE NOT EXISTS (
  SELECT 1 FROM issues WHERE student_id = 'STU001' AND book_id = 'BK002' AND status = 'Issued'
);
