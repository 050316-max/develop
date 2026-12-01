-- =============================================================================
-- 校园实验设备借用平台 —— 建表脚本（H2 2.2.x，MODE=MySQL）
-- 由 AppListener 在应用启动时自动执行；只建表，种子数据由 SeedData 写入。
-- =============================================================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(200) NOT NULL,
    real_name   VARCHAR(50),
    student_no  VARCHAR(30),
    phone       VARCHAR(30),
    email       VARCHAR(100),
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    status      TINYINT      NOT NULL DEFAULT 1,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS categories (
    id       BIGINT      AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(50) NOT NULL,
    code     VARCHAR(30),
    sort_no  INT         NOT NULL DEFAULT 0,
    CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS equipment (
    id            BIGINT      AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(40) NOT NULL,
    name          VARCHAR(100)NOT NULL,
    category_id   BIGINT,
    model         VARCHAR(80),
    brand         VARCHAR(80),
    location      VARCHAR(100),
    total_qty     INT         NOT NULL DEFAULT 0,
    available_qty INT         NOT NULL DEFAULT 0,
    unit          VARCHAR(10) NOT NULL DEFAULT '台',
    status        VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    description   CLOB,
    created_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_equipment_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS borrows (
    id            BIGINT      AUTO_INCREMENT PRIMARY KEY,
    borrow_no     VARCHAR(30) NOT NULL,
    user_id       BIGINT      NOT NULL,
    equipment_id  BIGINT      NOT NULL,
    quantity      INT         NOT NULL DEFAULT 1,
    purpose       VARCHAR(200),
    apply_time    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approve_time  TIMESTAMP,
    approve_by    BIGINT,
    start_time    TIMESTAMP,
    due_time      TIMESTAMP   NOT NULL,
    return_time   TIMESTAMP,
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    remark        VARCHAR(500),
    reject_reason VARCHAR(200),
    overdue_days  INT         NOT NULL DEFAULT 0,
    fine          DECIMAL(10,2) NOT NULL DEFAULT 0,
    CONSTRAINT uk_borrows_no UNIQUE (borrow_no)
);

CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT       AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(30)  NOT NULL,
    title      VARCHAR(120) NOT NULL,
    content    VARCHAR(1000),
    link       VARCHAR(200),
    read_flag  TINYINT      NOT NULL DEFAULT 0,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS articles (
    id         BIGINT       AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    category   VARCHAR(50),
    tags       VARCHAR(200),
    summary    VARCHAR(500),
    content    CLOB         NOT NULL,
    author_id  BIGINT,
    views      INT          NOT NULL DEFAULT 0,
    status     VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED',
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS qa_logs (
    id         BIGINT      AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT,
    question   VARCHAR(500)NOT NULL,
    answer     CLOB,
    article_id BIGINT,
    score      DECIMAL(8,4) NOT NULL DEFAULT 0,
    source     VARCHAR(20) NOT NULL DEFAULT 'LOCAL',
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_equipment_category ON equipment (category_id);
CREATE INDEX IF NOT EXISTS idx_equipment_status   ON equipment (status);
CREATE INDEX IF NOT EXISTS idx_borrows_user       ON borrows (user_id);
CREATE INDEX IF NOT EXISTS idx_borrows_status     ON borrows (status);
CREATE INDEX IF NOT EXISTS idx_borrows_due        ON borrows (due_time);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications (user_id, read_flag);
CREATE INDEX IF NOT EXISTS idx_articles_status    ON articles (status);
CREATE INDEX IF NOT EXISTS idx_qa_logs_time       ON qa_logs (created_at);
