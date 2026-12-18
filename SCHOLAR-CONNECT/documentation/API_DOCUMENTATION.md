# REST API Documentation

Base URL: `http://localhost:8080/api`

## Health & Authentication
- `GET /health` — Service health check (`{"status":"UP"}`)
- `POST /auth/register` — Register student account, initialize profile/preferences, queue verification email
- `POST /auth/login` — Authenticate and receive JWT + `preferredLanguage`
- `POST /auth/logout` — Log out current session
- `GET /auth/me` — Get current authenticated user info
- `GET /auth/verify-email?token=...` — Verify email address
- `POST /auth/resend-verification` — Resend verification email
- `POST /auth/forgot-password` — Request password reset token (requires verified email)
- `POST /auth/reset-password` — Reset password using token
- `POST /auth/change-password` — Change password for authenticated user

## Student Profile, Favourites, Recommendations & Notifications
- `GET /students/profile` / `PUT /students/profile` — View and update student profile
- `PUT /students/language` — Persist preferred UI/notification language (`en`, `ta`, `hi`, `te`, `ml`, `kn`)
- `GET /students/notification-preferences` / `PUT /students/notification-preferences` — Configure email alert preferences
- `GET /students/notifications` — List in-app notifications
- `POST /students/notifications/{id}/read` (also `PUT`) — Mark single notification as read
- `POST /students/notifications/read-all` — Mark all notifications as read
- `GET /recommendations?lang=...` — Personalized preliminary scholarship recommendations with reasons
- `POST /eligibility/check?lang=...` — Check eligibility with profile or form overrides
- `GET /applications` / `POST /applications` — List and submit student applications

## Scholarships (Public & Student)
- `GET /scholarships?lang=&search=&category=&status=` — Search and filter published scholarships with translations & fallback
- `GET /scholarships/highlights?lang=` — `recentlyDiscovered` and `closingSoon` highlights
- `GET /scholarships/{id}?lang=` — Full details with official website, application portal, reference links & verification info
- `POST /scholarships/{id}/favourite` — Toggle bookmark in `scholarship_favourites`
- `GET /scholarships/favourites?lang=` — List saved scholarships

## Administrator (`ROLE_ADMIN` required)
- `GET /admin/dashboard` — Live counts, status breakdown, and monthly application series
- `GET /admin/students` — Registered students directory
- `GET /admin/scholarships` / `POST /admin/scholarships` / `PUT /admin/scholarships/{id}` / `DELETE /admin/scholarships/{id}` — Full scholarship CRUD
- `GET /admin/scholarships/{id}/translations` / `POST /admin/scholarships/{id}/translations` — Manage multilingual translations
- `GET /admin/applications` / `PUT /admin/applications/{id}/status` — Review and update applications (triggers email notification)
- `GET /admin/criteria` / `PUT /admin/criteria` — Manage default criteria
- `GET /admin/email-logs` — View SMTP email delivery audit log
- `GET /admin/settings` / `PUT /admin/settings` — View and update administrator display name & language
- `GET /admin/discovery/sources` / `POST /admin/discovery/sources` / `PATCH /admin/discovery/sources/{id}/toggle` / `DELETE /admin/discovery/sources/{id}` — Manage external sources
- `POST /admin/discovery/run` / `POST /admin/discovery/run/{sourceId}` — Trigger external discovery
- `POST /admin/discovery/refresh-statuses` — Recalculate live scholarship statuses
- `GET /admin/discovery/verification-queue` / `POST /admin/discovery/verify/{scholarshipId}` — Verify and publish discovered scholarships
- `GET /admin/discovery/logs` — View discovery run history
