ALTER TABLE scholarships
    ADD COLUMN official_website_url VARCHAR(500) NULL AFTER instructions,
    ADD COLUMN application_portal_url VARCHAR(500) NULL AFTER official_website_url,
    ADD COLUMN source_reference_url VARCHAR(500) NULL AFTER application_portal_url,
    ADD COLUMN is_official_domain BOOLEAN NOT NULL DEFAULT FALSE AFTER source_reference_url;

CREATE TABLE IF NOT EXISTS scholarship_translations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scholarship_id BIGINT NOT NULL,
    language_code VARCHAR(10) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    eligibility TEXT,
    instructions TEXT,
    is_reviewed BOOLEAN NOT NULL DEFAULT FALSE,
    translation_source VARCHAR(60) NOT NULL DEFAULT 'MANUAL',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_scholarship_lang UNIQUE (scholarship_id, language_code),
    CONSTRAINT fk_translation_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(id) ON DELETE CASCADE,
    INDEX idx_translation_lang (language_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
