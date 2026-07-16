-- COACHING TABLE
CREATE TABLE coaching (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    logo_url        VARCHAR(500),
    owner_name      VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    phone           VARCHAR(20),
    address         TEXT,
    about_us        TEXT,
    website_url     VARCHAR(300),
    plan            VARCHAR(50)     NOT NULL DEFAULT 'BASIC',
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- USER TABLE (SUPER_ADMIN, COACHING_ADMIN, TEACHER, STUDENT)
CREATE TABLE app_user (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36),
    name            VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    password_hash   VARCHAR(255)    NOT NULL,
    phone           VARCHAR(20),
    role            ENUM('SUPER_ADMIN','COACHING_ADMIN','TEACHER','STUDENT') NOT NULL,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id) ON DELETE SET NULL
);

-- ENROLLMENT FORMAT
CREATE TABLE enrollment_format (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL UNIQUE,
    template        VARCHAR(100)    NOT NULL DEFAULT '{PREFIX}-{NUMBER}',
    padding_length  TINYINT         NOT NULL DEFAULT 4,
    prefix_override VARCHAR(20),
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (coaching_id) REFERENCES coaching(id)
);

-- ENROLLMENT COUNTER
CREATE TABLE enrollment_counter (
    id              CHAR(36)        NOT NULL PRIMARY KEY,
    coaching_id     CHAR(36)        NOT NULL,
    counter_key     VARCHAR(200)    NOT NULL,
    `last_value`      BIGINT          NOT NULL DEFAULT 0,
    UNIQUE KEY uq_counter_key (counter_key),
    FOREIGN KEY (coaching_id) REFERENCES coaching(id)
);

-- SUPER ADMIN seed (password: Admin@1234)
-- bcrypt hash of "Admin@123"
INSERT INTO app_user (id, coaching_id, name, email, password_hash, role, is_active)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    NULL,
    'Super Admin',
    'admin@platform.com',
    '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
    'SUPER_ADMIN',
    TRUE
);