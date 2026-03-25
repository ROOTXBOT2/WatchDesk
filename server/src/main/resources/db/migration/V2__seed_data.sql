-- 초기 데이터 시딩

-- 본사 지점
INSERT INTO branches (name, address, is_active) VALUES
('본사', '경기도 용인시 기흥구', TRUE),
('용인 1호점', '경기도 용인시 기흥구 1호점', TRUE),
('용인 2호점', '경기도 용인시 기흥구 2호점', TRUE);

-- 관리자 계정 (password: admin123)
-- BCrypt hash of 'admin123'
INSERT INTO users (username, password_hash, display_name, branch_id, role, permission) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '시스템 관리자', 1, 'admin', 'read_write');
