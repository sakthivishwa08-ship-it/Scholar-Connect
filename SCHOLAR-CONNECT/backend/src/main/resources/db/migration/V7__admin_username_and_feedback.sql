ALTER TABLE users
    ADD COLUMN username VARCHAR(80) NULL AFTER full_name,
    ADD CONSTRAINT uk_users_username UNIQUE (username);

CREATE TABLE IF NOT EXISTS student_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    category VARCHAR(80) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    rating INT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'NEW',
    admin_response TEXT NULL,
    responded_by_user_id BIGINT NULL,
    responded_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_feedback_status (status),
    INDEX idx_feedback_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed the 7 verified official & external scholarship portals
INSERT INTO scholarship_sources (name, source_type, source_url, official_website_url, provider_type, active, robots_respected, rate_limit_ms, last_retrieved_at)
VALUES
    ('National Scholarship Portal (NSP)', 'PORTAL', 'https://scholarships.gov.in/', 'https://scholarships.gov.in/', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('Tamil Nadu e-District', 'PORTAL', 'https://www.tnesevai.tn.gov.in/', 'https://www.tnesevai.tn.gov.in/', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('Tamil Nadu Adi Dravidar and Tribal Welfare Department', 'PORTAL', 'https://www.tn.gov.in/department/12', 'https://www.tn.gov.in/department/12', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('University Grants Commission (UGC)', 'PORTAL', 'https://www.ugc.gov.in/', 'https://www.ugc.gov.in/', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('All India Council for Technical Education (AICTE)', 'PORTAL', 'https://www.aicte-india.org/', 'https://www.aicte-india.org/', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('National Council for Educational Research and Training (NCERT)', 'PORTAL', 'https://ncert.nic.in/', 'https://ncert.nic.in/', 'GOVERNMENT', TRUE, TRUE, 2000, NOW()),
    ('Buddy4Study', 'PORTAL', 'https://www.buddy4study.com/', 'https://www.buddy4study.com/', 'THIRD_PARTY', TRUE, TRUE, 2500, NOW())
ON DUPLICATE KEY UPDATE
    official_website_url = VALUES(official_website_url),
    provider_type = VALUES(provider_type),
    last_retrieved_at = NOW();
