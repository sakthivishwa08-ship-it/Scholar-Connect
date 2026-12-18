# Database Schema (`scholar_connect`)

- **Engine**: MySQL Community Server (`26.10.0` / `8.0+`), `InnoDB`
- **Character Set / Collation**: `utf8mb4` / `utf8mb4_unicode_ci` (full Indic Unicode support for Tamil, Hindi, Telugu, Malayalam, Kannada)
- **Schema Management**: Flyway (`backend/src/main/resources/db/migration/V1`–`V5`) with `spring.jpa.hibernate.ddl-auto=validate`

## Tables Overview

1. **`users`**: Accounts (`STUDENT` / `ADMIN`), BCrypt `password_hash`, `preferred_language`, `email_verified`, `active`.
2. **`student_profiles`**: 1:1 with `users`; stores personal, contact, family, bank (masked), academic (`education_level`, `course_name`, `college_name`, `percentage`), `annual_income`, `state`, `community`, `first_graduate`, `ready_documents`, `preferred_language`.
3. **`scholarships`**: Core catalog + `provider_name`, `provider_type`, `official_website_url`, `application_portal_url`, `source_reference_url`, `is_official_domain`, `live_status`, `is_published`, `is_externally_discovered`, `is_sample`, `content_hash`, `last_retrieved_at`.
4. **`scholarship_translations`**: Per-language localized `title`, `description`, `eligibility`, `instructions`, `is_reviewed`, `translation_source`, unique `(scholarship_id, language_code)`.
5. **`scholarship_sources`**: External RSS/HTML/API portals (`source_url`, `official_website_url`, `provider_type`, `robots_respected`, `rate_limit_ms`, `last_retrieved_at`, `last_status`).
6. **`scholarship_verification`**: 1:1 provenance & admin verification (`verification_status`, `source_website`, `official_provider_url`, `reference_article_url`, `official_domain_verified`, `last_retrieved_at`, `last_verified_at`, `verified_by_user_id`).
7. **`scholarship_favourites`**: Bookmarked scholarships per student (`UNIQUE(user_id, scholarship_id)`).
8. **`scholarship_discovery_logs`**: Execution audit logs (`records_found`, `records_created`, `records_updated`, `duplicates_skipped`, `status`, `error_message`).
9. **`applications`**: Student applications (`application_code`, `status`, `current_step`, `notes`, `UNIQUE(user_id, scholarship_id)`).
10. **`eligibility_criteria`**: Reusable administrator eligibility baseline.
11. **`student_notification_preferences`**: Opt-in toggles (`email_enabled`, `new_scholarship_alerts`, `deadline_reminders`, `application_updates`, `preferred_language`).
12. **`email_notifications`**: Email audit + deduplication (`dedup_key` UNIQUE, `status`: `SENT`/`FAILED`/`SKIPPED`).
13. **`email_verification_tokens`**: Single-use verification and password reset tokens with expiration.
14. **`in_app_notifications`**: Read/unread in-app alerts for students.
