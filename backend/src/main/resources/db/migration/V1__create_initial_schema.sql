-- =========================================================
-- V1 — Initial schema: books, members, transactions
-- =========================================================

CREATE TABLE books (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    title             VARCHAR(255) NOT NULL,
    author            VARCHAR(255) NOT NULL,
    isbn              VARCHAR(32)  NOT NULL,
    category          VARCHAR(128) NULL,
    total_copies      INT          NOT NULL,
    available_copies  INT          NOT NULL,
    shelf_location    VARCHAR(64)  NULL,
    deleted           BOOLEAN      NOT NULL DEFAULT FALSE,
    version           BIGINT       NOT NULL DEFAULT 0,
    created_at        DATETIME(6)  NOT NULL,
    updated_at        DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_books_total_copies_nonneg     CHECK (total_copies >= 0),
    CONSTRAINT chk_books_available_copies_nonneg CHECK (available_copies >= 0),
    CONSTRAINT chk_books_available_le_total      CHECK (available_copies <= total_copies)
) ENGINE=InnoDB;

-- Unique index on isbn (the entity also declares it, but we keep it explicit here
-- so the DB enforces it independently of Hibernate's ddl mode).
CREATE UNIQUE INDEX idx_books_isbn     ON books (isbn);
CREATE INDEX        idx_books_title    ON books (title);
CREATE INDEX        idx_books_author   ON books (author);
CREATE INDEX        idx_books_category ON books (category);

CREATE TABLE members (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(128) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    status      VARCHAR(16)  NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE UNIQUE INDEX idx_members_email  ON members (email);
CREATE INDEX        idx_members_status ON members (status);

CREATE TABLE transactions (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    book_id      BIGINT       NOT NULL,
    member_id    BIGINT       NOT NULL,
    issued_at    DATETIME(6)  NOT NULL,
    due_date     DATE         NOT NULL,
    returned_at  DATETIME(6)  NULL,
    status       VARCHAR(16)  NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tx_book   FOREIGN KEY (book_id)   REFERENCES books (id),
    CONSTRAINT fk_tx_member FOREIGN KEY (member_id) REFERENCES members (id)
) ENGINE=InnoDB;

CREATE INDEX idx_tx_book                ON transactions (book_id);
CREATE INDEX idx_tx_member              ON transactions (member_id);
CREATE INDEX idx_tx_status              ON transactions (status);
CREATE INDEX idx_tx_member_book_status  ON transactions (member_id, book_id, status);
