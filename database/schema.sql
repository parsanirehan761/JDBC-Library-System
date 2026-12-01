CREATE DATABASE IF NOT EXISTS library_management_system
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE library_management_system;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'LIBRARIAN') NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS books (
    id INT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(240) NOT NULL,
    author VARCHAR(180) NOT NULL,
    publisher VARCHAR(180),
    category VARCHAR(100),
    publication_year SMALLINT,
    quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    shelf_number VARCHAR(40),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_book_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_book_available CHECK (available_quantity >= 0 AND available_quantity <= quantity),
    INDEX idx_books_title (title),
    INDEX idx_books_category (category)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS members (
    id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(180) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(500),
    registration_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    INDEX idx_members_name (full_name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS borrow_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id INT NOT NULL,
    book_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    fine_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    fine_paid BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('ISSUED', 'RETURNED') NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT fk_borrow_member FOREIGN KEY (member_id) REFERENCES members(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_borrow_dates CHECK (due_date >= issue_date),
    INDEX idx_borrow_status_due (status, due_date),
    INDEX idx_borrow_member (member_id),
    INDEX idx_borrow_book (book_id),
    INDEX idx_borrow_issue_date (issue_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS fine_payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(40) NOT NULL,
    CONSTRAINT fk_fine_transaction FOREIGN KEY (transaction_id) REFERENCES borrow_transactions(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_fine_payment_amount CHECK (amount > 0),
    INDEX idx_fine_payment_date (payment_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS activity_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action VARCHAR(80) NOT NULL,
    description VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_user FOREIGN KEY (user_id) REFERENCES users(id) ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_activity_created (created_at)
) ENGINE=InnoDB;
