# Entity Relationship Diagram

```mermaid
erDiagram
    users ||--o| student_profiles : owns
    users ||--o| student_notification_preferences : configures
    users ||--o{ email_verification_tokens : uses
    users ||--o{ applications : submits
    users ||--o{ scholarship_favourites : saves
    users ||--o{ email_notifications : receives
    users ||--o{ in_app_notifications : receives

    scholarships ||--o{ scholarship_translations : has_translations
    scholarships ||--o| scholarship_verification : verified_by
    scholarships ||--o{ scholarship_favourites : favourited_in
    scholarships ||--o{ applications : receives
    scholarships }o--o| scholarship_sources : discovered_from
    scholarship_sources ||--o{ scholarship_discovery_logs : logs
```
