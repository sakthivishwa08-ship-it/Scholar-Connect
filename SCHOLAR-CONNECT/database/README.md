# Database

Flyway manages the versioned MySQL schema (`utf8mb4_unicode_ci`) directly from:

`backend/src/main/resources/db/migration/`

Migrations:
1. `V1__core_schema.sql` — `users`, `student_profiles`, `scholarships`, `applications`, `eligibility_criteria`
2. `V2__official_links_and_translations.sql` — Official website/application portal URLs and `scholarship_translations`
3. `V3__discovery_verification_favourites.sql` — `scholarship_sources`, `scholarship_verification`, `scholarship_favourites`, `scholarship_discovery_logs`, and live status columns
4. `V4__email_notifications.sql` — `student_notification_preferences`, `email_notifications`, `email_verification_tokens`, `in_app_notifications`
5. `V5__seed_initial_data.sql` — Default criteria, real public scholarship portal sources, and sample scholarship records with multilingual translations
