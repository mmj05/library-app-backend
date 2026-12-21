-- Initial schema. Owned by Flyway; Hibernate runs with ddl-auto=validate.

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    first_name  VARCHAR(255) NOT NULL,
    last_name   VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at  TIMESTAMP(6),
    updated_at  TIMESTAMP(6),
    is_enabled  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE book (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(255) NOT NULL,
    author           VARCHAR(255) NOT NULL,
    description      TEXT,
    copies           INTEGER      NOT NULL CHECK (copies >= 0),
    copies_available INTEGER      NOT NULL CHECK (copies_available >= 0),
    category         VARCHAR(100),
    img              TEXT,
    version          BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT chk_book_available_le_copies CHECK (copies_available <= copies)
);
CREATE INDEX idx_book_category ON book (category);

CREATE TABLE checkout (
    id            BIGSERIAL PRIMARY KEY,
    user_email    VARCHAR(255) NOT NULL REFERENCES users (email) ON DELETE CASCADE,
    checkout_date DATE         NOT NULL,
    return_date   DATE         NOT NULL,
    book_id       BIGINT       NOT NULL REFERENCES book (id) ON DELETE CASCADE,
    CONSTRAINT uq_checkout_user_book UNIQUE (user_email, book_id)
);
CREATE INDEX idx_checkout_book_id ON checkout (book_id);

CREATE TABLE history (
    id            BIGSERIAL PRIMARY KEY,
    user_email    VARCHAR(255) NOT NULL REFERENCES users (email) ON DELETE CASCADE,
    checkout_date DATE         NOT NULL,
    returned_date DATE         NOT NULL,
    title         VARCHAR(255),
    author        VARCHAR(255),
    description   TEXT,
    img           TEXT
);
CREATE INDEX idx_history_user_email ON history (user_email);

CREATE TABLE review (
    id                 BIGSERIAL PRIMARY KEY,
    user_email         VARCHAR(255)     NOT NULL REFERENCES users (email) ON DELETE CASCADE,
    date               DATE,
    rating             DOUBLE PRECISION NOT NULL CHECK (rating >= 0 AND rating <= 5),
    book_id            BIGINT           NOT NULL REFERENCES book (id) ON DELETE CASCADE,
    review_description TEXT,
    CONSTRAINT uq_review_user_book UNIQUE (user_email, book_id)
);
CREATE INDEX idx_review_book_id ON review (book_id);

CREATE TABLE message (
    id          BIGSERIAL PRIMARY KEY,
    user_email  VARCHAR(255) NOT NULL REFERENCES users (email) ON DELETE CASCADE,
    title       VARCHAR(255) NOT NULL,
    question    TEXT         NOT NULL,
    admin_email VARCHAR(255),
    response    TEXT,
    closed      BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_message_user_email ON message (user_email);
CREATE INDEX idx_message_closed ON message (closed);

CREATE TABLE payment (
    id         BIGSERIAL PRIMARY KEY,
    user_email VARCHAR(255)  NOT NULL UNIQUE REFERENCES users (email) ON DELETE CASCADE,
    amount     NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (amount >= 0)
);
