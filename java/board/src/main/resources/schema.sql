DROP TABLE IF EXISTS post_likes;
DROP TABLE IF EXISTS attachments;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS audit_events;

CREATE TABLE members (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    login_id      VARCHAR(20)  NOT NULL UNIQUE,
    nickname      VARCHAR(20)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(64)  NOT NULL,
    role          VARCHAR(10)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL,
    updated_at    TIMESTAMP    NOT NULL
);

CREATE TABLE categories (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    code       VARCHAR(20) NOT NULL UNIQUE,
    name       VARCHAR(50) NOT NULL,
    sort_order INT         NOT NULL,
    writable   BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE posts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT        NOT NULL REFERENCES categories (id),
    author_id   BIGINT        NOT NULL REFERENCES members (id),
    title       VARCHAR(200)  NOT NULL,
    content     VARCHAR(20000) NOT NULL,
    status      CHAR(1)       NOT NULL,
    view_count  INT           NOT NULL DEFAULT 0,
    like_count  INT           NOT NULL DEFAULT 0,
    notice      BOOLEAN       NOT NULL DEFAULT FALSE,
    tags        VARCHAR(500),
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NOT NULL
);

CREATE TABLE comments (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id    BIGINT        NOT NULL REFERENCES posts (id),
    author_id  BIGINT        NOT NULL REFERENCES members (id),
    parent_id  BIGINT        REFERENCES comments (id),
    content    VARCHAR(1000) NOT NULL,
    deleted    BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP     NOT NULL,
    updated_at TIMESTAMP     NOT NULL
);

CREATE TABLE attachments (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id       BIGINT       NOT NULL REFERENCES posts (id),
    original_name VARCHAR(100) NOT NULL,
    stored_name   VARCHAR(100) NOT NULL UNIQUE,
    size_bytes    BIGINT       NOT NULL,
    content_type  VARCHAR(100) NOT NULL,
    created_at    TIMESTAMP    NOT NULL
);

CREATE TABLE post_likes (
    post_id   BIGINT NOT NULL REFERENCES posts (id),
    member_id BIGINT NOT NULL REFERENCES members (id),
    PRIMARY KEY (post_id, member_id)
);

CREATE TABLE audit_events (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_id    BIGINT,
    action      VARCHAR(30)  NOT NULL,
    target      VARCHAR(100),
    client_ip   VARCHAR(45),
    occurred_at TIMESTAMP    NOT NULL
);
