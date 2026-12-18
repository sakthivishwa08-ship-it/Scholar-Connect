# Scholar Connect – Functionality & Button Audit

Every interactive element, button, form, and link across the React frontend has been audited and connected to Spring Boot REST APIs backed by MySQL.

## Public & Authentication Pages

| Button / Element | Page / Component | Expected Functionality | Backend API | Database Operation | Status |
|---|---|---|---|---|---|
| Language Selector | `PublicLayout`, `StudentLayout`, `AdminLayout`, `AuthPages` | Switch UI between `en`, `ta`, `hi`, `te`, `ml`, `kn` and persist across sessions | `PUT /api/students/language` | Updates `users.preferred_language`, `student_profiles.preferred_language`, `student_notification_preferences.preferred_language` | Functional |
| Explore Scholarships / Get Started / Login | `Home.jsx`, `PublicLayout.jsx` | Navigate to `/student/explore`, `/signup`, `/login` | — | — | Functional |
| Continue as Student / Admin | `LoginSelection` | Navigate to role-specific login form | — | — | Functional |
| Sign in | `StudentLogin` / `AdminLogin` | Authenticate credentials and store JWT + preferred language | `POST /api/auth/login` | Reads `users` & verifies BCrypt hash | Functional |
| Create account | `StudentSignup` | Register student, create profile & prefs, queue verification email | `POST /api/auth/register` | Inserts `users`, `student_profiles`, `student_notification_preferences`, `email_verification_tokens`, `email_notifications` | Functional |
| Verify Email | `VerifyEmail` | Validate token and mark email verified | `GET /api/auth/verify-email` | Updates `users.email_verified`, `email_verification_tokens.used_at` | Functional |
| Forgot / Reset Password | `ForgotPassword`, `ResetPassword` | Request reset token (verified email) & update password | `POST /api/auth/forgot-password`, `POST /api/auth/reset-password` | Creates/consumes token, updates `users.password_hash` | Functional |
| Logout | `StudentLayout`, `AdminLayout` | Invalidate session and clear auth token | `POST /api/auth/logout` | Stateless JWT session cleared | Functional |

## Student Pages

| Button / Element | Page / Component | Expected Functionality | Backend API | Database Operation | Status |
|---|---|---|---|---|---|
| Save profile | `Profile` | Save personal, contact, family, bank, academic & document checklist | `GET/PUT /api/students/profile` | Upserts `student_profiles` | Functional |
| Search & Filters (Category, Status) | `Explore` | Search & filter scholarships by category, query, and live status | `GET /api/scholarships` | Queries `scholarships` & `scholarship_translations` | Functional |
| Heart / Save to Favourites | `Explore`, `ScholarshipDetails`, `Favourites` | Bookmark or remove scholarship from favourites | `POST /api/scholarships/{id}/favourite`, `GET /api/scholarships/favourites` | Inserts/deletes `scholarship_favourites` | Functional |
| Visit Official Website / Apply Here / Reference | `Explore`, `ScholarshipDetails`, `Recommended` | Open validated external portal links in a new tab (`noopener noreferrer`) | `GET /api/scholarships/{id}` | Reads `official_website_url`, `application_portal_url`, `source_reference_url` | Functional |
| Share | `ScholarshipDetails` | Share or copy scholarship details link | — | — | Functional |
| Apply Now / Submit | `Explore` | Record student application | `POST /api/applications` | Inserts/updates `applications` | Functional |
| Check Eligibility | `Eligibility` | Evaluate profile against scholarship criteria | `POST /api/eligibility/check` | Reads `scholarships` & `student_profiles` | Functional |
| Recommended Scholarships | `Recommended` | Display ranked preliminary matches with reasons & missing fields | `GET /api/recommendations` | Reads `scholarships`, `student_profiles`, `scholarship_translations` | Functional |
| Track -> | `Applications`, `Tracking` | Inspect real application milestones & status timeline | `GET /api/applications` | Reads `applications` joined with `scholarships` | Functional |
| Mark as read / Mark all as read | `Notifications` | Mark notification(s) as read | `POST /api/students/notifications/{id}/read`, `POST /api/students/notifications/read-all` | Updates `in_app_notifications.is_read` | Functional |
| Save preferences / Resend Verification / Update Password | `Settings` | Save email notification preferences, preferred language, resend verification, change password | `GET/PUT /api/students/notification-preferences`, `POST /api/auth/resend-verification`, `POST /api/auth/change-password` | Updates `student_notification_preferences`, `users` | Functional |

## Administrator Pages

| Button / Element | Page / Component | Expected Functionality | Backend API | Database Operation | Status |
|---|---|---|---|---|---|
| Dashboard Metrics & Charts | `AdminDashboard`, `Reports` | Live counts, status breakdown pie, monthly bar chart | `GET /api/admin/dashboard` | Aggregates `users`, `scholarships`, `scholarship_verification`, `applications` | Functional |
| Export CSV | `ManageStudents` | Export filtered student records to CSV | `GET /api/admin/students` | Reads `users` & `student_profiles` | Functional |
| Save scholarship | `AddScholarship` | Create scholarship with validated URLs and calculated live status | `POST /api/admin/scholarships` | Inserts `scholarships` & `scholarship_verification` | Functional |
| Edit / Translate / Delete | `ManageScholarships` | Edit scholarship, manage translations (`ta`/`hi`/`te`/`ml`/`kn`), delete scholarship | `PUT/DELETE /api/admin/scholarships/{id}`, `POST /api/admin/scholarships/{id}/translations` | Updates/deletes `scholarships`, upserts `scholarship_translations` | Functional |
| Run Discovery / Refresh Statuses / Verify & Publish / Reject / Toggle / Delete Source | `AdminDiscovery` | Run external discovery, verify & publish pending scholarships, manage sources | `GET/POST/PATCH/DELETE /api/admin/discovery/*` | Updates `scholarship_sources`, `scholarships`, `scholarship_verification`, `scholarship_discovery_logs` | Functional |
| Update Application Status | `ManageApplications` | Update student application stage & send email alert | `PUT /api/admin/applications/{id}/status` | Updates `applications`, inserts `email_notifications` & `in_app_notifications` | Functional |
| Save criteria | `Criteria` | Save default eligibility criteria | `PUT /api/admin/criteria` | Updates `eligibility_criteria` | Functional |
| Save Admin Settings / Change Password | `AdminSettings` | Update admin display name & password | `GET/PUT /api/admin/settings`, `POST /api/auth/change-password` | Updates `users` | Functional |
