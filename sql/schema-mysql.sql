-- =============================================================================
-- 校园实验设备借用平台 —— 建表脚本（MySQL 8.0，可选部署方案）
-- 使用方式：先在 MySQL 中 CREATE DATABASE labkb DEFAULT CHARSET utf8mb4;
--          再执行本脚本，然后用 -Dlabdb.url=... 启动 Tomcat（见 docs/04）
-- 与 schema-h2.sql 结构一致，仅类型/自增/索引写法按 MySQL 语法调整。
-- =============================================================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(200) NOT NULL,
    real_name   VARCHAR(50)  DEFAULT NULL,
    student_no  VARCHAR(30)  DEFAULT NULL,
    phone       VARCHAR(30)  DEFAULT NULL,
    email       VARCHAR(100) DEFAULT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    status      TINYINT      NOT NULL DEFAULT 1,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS categories (
    id       BIGINT      NOT NULL AUTO_INCREMENT,
    name     VARCHAR(50) NOT NULL,
    code     VARCHAR(30) DEFAULT NULL,
    sort_no  INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS equipment (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    code          VARCHAR(40) NOT NULL,
    name          VARCHAR(100)NOT NULL,
    category_id   BIGINT      DEFAULT NULL,
    model         VARCHAR(80) DEFAULT NULL,
    brand         VARCHAR(80) DEFAULT NULL,
    location      VARCHAR(100)DEFAULT NULL,
    total_qty     INT         NOT NULL DEFAULT 0,
    available_qty INT         NOT NULL DEFAULT 0,
    unit          VARCHAR(10) NOT NULL DEFAULT '台',
    status        VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    description   MEDIUMTEXT,
    created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_equipment_code (code),
    KEY idx_equipment_category (category_id),
    KEY idx_equipment_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS borrows (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    borrow_no     VARCHAR(30) NOT NULL,
    user_id       BIGINT      NOT NULL,
    equipment_id  BIGINT      NOT NULL,
    quantity      INT         NOT NULL DEFAULT 1,
    purpose       VARCHAR(200)DEFAULT NULL,
    apply_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approve_time  DATETIME    DEFAULT NULL,
    approve_by    BIGINT      DEFAULT NULL,
    start_time    DATETIME    DEFAULT NULL,
    due_time      DATETIME    NOT NULL,
    return_time   DATETIME    DEFAULT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    remark        VARCHAR(500)DEFAULT NULL,
    reject_reason VARCHAR(200)DEFAULT NULL,
    overdue_days  INT         NOT NULL DEFAULT 0,
    fine          DECIMAL(10,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_borrows_no (borrow_no),
    KEY idx_borrows_user (user_id),
    KEY idx_borrows_status (status),
    KEY idx_borrows_due (due_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    type       VARCHAR(30)  NOT NULL,
    title      VARCHAR(120) NOT NULL,
    content    VARCHAR(1000)DEFAULT NULL,
    link       VARCHAR(200) DEFAULT NULL,
    read_flag  TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notifications_user (user_id, read_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS articles (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    title      VARCHAR(200) NOT NULL,
    category   VARCHAR(50)  DEFAULT NULL,
    tags       VARCHAR(200) DEFAULT NULL,
    summary    VARCHAR(500) DEFAULT NULL,
    content    MEDIUMTEXT   NOT NULL,
    author_id  BIGINT       DEFAULT NULL,
    views      INT          NOT NULL DEFAULT 0,
    status     VARCHAR(20)  NOT NULL DEFAULT 'PUBLISHED',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_articles_status (status),
    FULLTEXT KEY ft_articles_title (title, summary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS qa_logs (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       DEFAULT NULL,
    question   VARCHAR(500) NOT NULL,
    answer     MEDIUMTEXT,
    article_id BIGINT       DEFAULT NULL,
    score      DECIMAL(8,4) NOT NULL DEFAULT 0,
    source     VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_qa_logs_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
