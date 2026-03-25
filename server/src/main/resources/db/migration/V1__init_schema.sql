-- WatchDesk 초기 스키마

-- pgvector 확장 (안면인식 준비, 설치되지 않은 경우 무시)
-- CREATE EXTENSION IF NOT EXISTS vector;

-- 지점
CREATE TABLE branches (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 사용자 계정
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(50),
    branch_id INTEGER REFERENCES branches(id),
    role VARCHAR(20) NOT NULL CHECK (role IN ('admin', 'staff')),
    permission VARCHAR(20) NOT NULL DEFAULT 'read_write' CHECK (permission IN ('read_only', 'read_write')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 블랙리스트 고객
CREATE TABLE customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10) CHECK (gender IN ('M', 'F', 'unknown')),
    features TEXT,
    reason TEXT NOT NULL,
    grade VARCHAR(20) NOT NULL DEFAULT 'blacklist',
    registered_by INTEGER REFERENCES users(id),
    branch_id INTEGER REFERENCES branches(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 고객 사진
CREATE TABLE customer_photos (
    id SERIAL PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    file_path VARCHAR(500) NOT NULL,
    original_filename VARCHAR(255),
    file_size INTEGER,
    -- face_vector vector(512),  -- 안면인식 벡터 (pgvector 설치 후 활성화)
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 활동 로그
CREATE TABLE activity_logs (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id),
    branch_id INTEGER REFERENCES branches(id),
    action VARCHAR(50) NOT NULL,
    target_type VARCHAR(50),
    target_id INTEGER,
    details JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 알림 이력
CREATE TABLE alerts (
    id SERIAL PRIMARY KEY,
    customer_id INTEGER REFERENCES customers(id),
    branch_id INTEGER REFERENCES branches(id),
    alert_type VARCHAR(50) DEFAULT 'manual',
    acknowledged_by INTEGER REFERENCES users(id),
    acknowledged_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 인덱스
CREATE INDEX idx_customers_branch_id ON customers(branch_id);
CREATE INDEX idx_customers_grade ON customers(grade);
CREATE INDEX idx_customers_is_active ON customers(is_active);
CREATE INDEX idx_customers_updated_at ON customers(updated_at);
CREATE INDEX idx_customers_name ON customers(name);
CREATE INDEX idx_customer_photos_customer_id ON customer_photos(customer_id);
CREATE INDEX idx_activity_logs_user_id ON activity_logs(user_id);
CREATE INDEX idx_activity_logs_created_at ON activity_logs(created_at);
CREATE INDEX idx_alerts_branch_id ON alerts(branch_id);
CREATE INDEX idx_alerts_created_at ON alerts(created_at);
CREATE INDEX idx_users_branch_id ON users(branch_id);
