-- =====================================
-- KÜTÜPHANE YÖNETİM SİSTEMİ
-- VERİTABANI ŞEMASI
-- =====================================

-- 1. Kitaplar
CREATE TABLE Books (
    book_id SERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    isbn VARCHAR(20) UNIQUE,
    category VARCHAR(50),
    publication_year INT
);

-- 2. Kitap kopyaları
CREATE TABLE BookCopies (
    copy_id SERIAL PRIMARY KEY,
    book_id INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Available',

    CONSTRAINT fk_book
        FOREIGN KEY (book_id)
        REFERENCES Books(book_id),

    CONSTRAINT chk_copy_status
        CHECK (status IN ('Available', 'Borrowed', 'Damaged'))
);

-- 3. Üyeler
CREATE TABLE Members (
    member_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    registration_date DATE NOT NULL DEFAULT CURRENT_DATE
);

-- 4. Ödünç kayıtları
CREATE TABLE Loans (
    loan_id SERIAL PRIMARY KEY,
    copy_id INT NOT NULL,
    member_id INT NOT NULL,
    loan_date DATE NOT NULL DEFAULT CURRENT_DATE,
    due_date DATE NOT NULL,
    return_date DATE,

    CONSTRAINT fk_loan_copy
        FOREIGN KEY (copy_id)
        REFERENCES BookCopies(copy_id),

    CONSTRAINT fk_loan_member
        FOREIGN KEY (member_id)
        REFERENCES Members(member_id),

    CONSTRAINT chk_loan_dates
        CHECK (due_date >= loan_date),

    CONSTRAINT chk_return_date
        CHECK (return_date IS NULL OR return_date >= loan_date)
);

-- Aynı kitap kopyasının birden fazla aktif ödüncü olamaz.
CREATE UNIQUE INDEX uq_active_loan_per_copy
ON Loans(copy_id)
WHERE return_date IS NULL;