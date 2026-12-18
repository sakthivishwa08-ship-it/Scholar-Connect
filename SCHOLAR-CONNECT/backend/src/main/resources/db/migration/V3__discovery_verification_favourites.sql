CREATE TABLE IF NOT EXISTS scholarship_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    source_type VARCHAR(30) NOT NULL DEFAULT 'HTML',
    source_url VARCHAR(500) NOT NULL,
    official_website_url VARCHAR(500),
    provider_type VARCHAR(40) NOT NULL DEFAULT 'GOVERNMENT',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    robots_respected BOOLEAN NOT NULL DEFAULT TRUE,
    rate_limit_ms INT NOT NULL DEFAULT 1500,
    last_retrieved_at TIMESTAMP NULL,
    last_status VARCHAR(40),
    last_error TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_scholarship_sources_url UNIQUE (source_url),
    INDEX idx_sources_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE scholarships
    ADD COLUMN source_id BIGINT NULL AFTER is_official_domain,
    ADD COLUMN live_status VARCHAR(40) NOT NULL DEFAULT 'VERIFICATION_REQUIRED' AFTER active,
    ADD COLUMN is_published BOOLEAN NOT NULL DEFAULT FALSE AFTER live_status,
    ADD COLUMN is_externally_discovered BOOLEAN NOT NULL DEFAULT FALSE AFTER is_published,
    ADD COLUMN is_sample BOOLEAN NOT NULL DEFAULT FALSE AFTER is_externally_discovered,
    ADD COLUMN content_hash VARCHAR(64) NULL AFTER is_sample,
    ADD COLUMN last_retrieved_at TIMESTAMP NULL AFTER content_hash,
    ADD CONSTRAINT fk_scholarships_source FOREIGN KEY (source_id) REFERENCES scholarship_sources(id) ON DELETE SET NULL,
    ADD INDEX idx_scholarships_live_status (live_status),
    ADD INDEX idx_scholarships_published (is_published),
    ADD UNIQUE INDEX uk_scholarships_content_hash (content_hash);

CREATE TABLE IF NOT EXISTS scholarship_verification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scholarship_id BIGINT NOT NULL,
    verification_status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    source_website VARCHAR(255),
    official_provider_url VARCHAR(500),
    reference_article_url VARCHAR(500),
    official_domain_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_retrieved_at TIMESTAMP NULL,
    last_verified_at TIMESTAMP NULL,
    verified_by_user_id BIGINT NULL,
    verification_notes TEXT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_verification_scholarship UNIQUE (scholarship_id),
    CONSTRAINT fk_verification_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(id) ON DELETE CASCADE,
    CONSTRAINT fk_verification_user FOREIGN KEY (verified_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_verification_status (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS scholarship_favourites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    scholarship_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_favourites_user_scholarship UNIQUE (user_id, scholarship_id),
    CONSTRAINT fk_favourites_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_favourites_scholarship FOREIGN KEY (scholarship_id) REFERENCES scholarships(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS scholarship_discovery_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_id BIGINT NULL,
    source_name VARCHAR(200),
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'RUNNING',
    records_found INT NOT NULL DEFAULT 0,
    records_created INT NOT NULL DEFAULT 0,
    records_updated INT NOT NULL DEFAULT 0,
    duplicates_skipped INT NOT NULL DEFAULT 0,
    error_message TEXT,
    CONSTRAINT fk_discovery_logs_source FOREIGN KEY (source_id) REFERENCES scholarship_sources(id) ON DELETE SET NULL,
    INDEX idx_discovery_logs_started (started_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
