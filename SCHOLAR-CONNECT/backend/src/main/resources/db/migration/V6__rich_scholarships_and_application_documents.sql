-- Add structured eligibility & document columns to student_profiles and scholarships
ALTER TABLE student_profiles
    ADD COLUMN grading_system VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE' AFTER percentage,
    ADD COLUMN cgpa DECIMAL(4,2) NULL AFTER grading_system,
    ADD COLUMN minority_status BOOLEAN NOT NULL DEFAULT FALSE AFTER religion,
    ADD COLUMN rural_area BOOLEAN NOT NULL DEFAULT FALSE AFTER village,
    ADD COLUMN institution_type VARCHAR(40) NULL AFTER college_name;

ALTER TABLE scholarships
    ADD COLUMN min_cgpa DECIMAL(4,2) NULL AFTER min_percentage,
    ADD COLUMN max_cgpa DECIMAL(4,2) NULL AFTER min_cgpa,
    ADD COLUMN max_percentage DECIMAL(5,2) NULL AFTER max_cgpa,
    ADD COLUMN min_income DECIMAL(14,2) NULL AFTER max_percentage,
    ADD COLUMN eligible_study_years VARCHAR(120) DEFAULT 'All' AFTER eligible_courses,
    ADD COLUMN institution_types VARCHAR(120) DEFAULT 'All' AFTER eligible_study_years,
    ADD COLUMN rural_only BOOLEAN NOT NULL DEFAULT FALSE AFTER first_graduate_required,
    ADD COLUMN minority_required BOOLEAN NOT NULL DEFAULT FALSE AFTER rural_only,
    ADD COLUMN required_documents TEXT NULL AFTER instructions,
    ADD COLUMN archived BOOLEAN NOT NULL DEFAULT FALSE AFTER active;

-- Extend applications for full tracking & admin review
ALTER TABLE applications
    ADD COLUMN doc_verification_status VARCHAR(40) NOT NULL DEFAULT 'PENDING' AFTER current_step,
    ADD COLUMN admin_remarks TEXT NULL AFTER notes,
    ADD COLUMN rejection_reason TEXT NULL AFTER admin_remarks,
    ADD COLUMN requested_document_types VARCHAR(255) NULL AFTER rejection_reason,
    ADD COLUMN reviewed_by_user_id BIGINT NULL AFTER requested_document_types,
    ADD COLUMN reviewed_at TIMESTAMP NULL AFTER reviewed_by_user_id;

-- Uploaded documents per application
CREATE TABLE IF NOT EXISTS application_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    document_type VARCHAR(60) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(120),
    file_size BIGINT NOT NULL,
    stored_path VARCHAR(500) NOT NULL,
    verification_status VARCHAR(40) NOT NULL DEFAULT 'UPLOADED',
    reviewer_remark TEXT NULL,
    verified_by_user_id BIGINT NULL,
    verified_at TIMESTAMP NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_app_doc_type UNIQUE (application_id, document_type),
    CONSTRAINT fk_app_doc_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    INDEX idx_app_doc_app_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Application status audit trail
CREATE TABLE IF NOT EXISTS application_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    from_status VARCHAR(40) NULL,
    to_status VARCHAR(40) NOT NULL,
    remarks TEXT NULL,
    changed_by_user_id BIGINT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_application FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    INDEX idx_history_app_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Configure the 10 clearly labelled demonstration scholarships
-- 1. Tamil Nadu Merit Excellence Scholarship
UPDATE scholarships
SET title = 'Tamil Nadu Merit Excellence Scholarship',
    provider_name = 'Tamil Nadu Education Foundation',
    provider_type = 'PRIVATE',
    category = 'Merit',
    amount_display = '₹50,000',
    amount_min = 50000.00,
    amount_max = 50000.00,
    description = 'Demo merit scholarship for undergraduate students domiciled in Tamil Nadu with strong academic standing.',
    eligibility_summary = 'Max income ₹2,50,000; Min 80% or 8.0/10 CGPA; All communities; Tamil Nadu; UG 1st–3rd Year; Govt or Private institutions.',
    instructions = 'Upload 10th certificate, 12th certificate, college marksheet, income certificate, and Aadhaar card.',
    required_documents = 'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD',
    educational_qualification = 'Undergraduate',
    education_level = 'Undergraduate',
    eligible_courses = 'All',
    eligible_study_years = '1st Year,2nd Year,3rd Year',
    institution_types = 'Government,Private',
    min_percentage = 80.00, max_percentage = 100.00,
    min_cgpa = 8.00, max_cgpa = 10.00,
    min_income = 0.00, max_family_income = 250000.00,
    eligible_states = 'Tamil Nadu',
    eligible_categories = 'All',
    eligible_gender = 'All',
    first_graduate_required = FALSE,
    rural_only = FALSE,
    minority_required = FALSE,
    application_start_date = DATE_SUB(CURDATE(), INTERVAL 15 DAY),
    application_deadline = DATE_ADD(CURDATE(), INTERVAL 35 DAY),
    official_website_url = NULL,
    application_portal_url = NULL,
    source_reference_url = NULL,
    is_official_domain = FALSE,
    live_status = 'CURRENTLY_OPEN',
    is_published = TRUE,
    is_sample = TRUE
WHERE content_hash = 'sample-national-merit-scholarship-v1';

-- 2. First Generation Graduate Support Scholarship
UPDATE scholarships
SET title = 'First Generation Graduate Support Scholarship',
    provider_name = 'Student Development Trust',
    provider_type = 'PRIVATE',
    category = 'Community',
    amount_display = '₹40,000',
    amount_min = 40000.00,
    amount_max = 40000.00,
    description = 'Demo financial support for first-generation undergraduate students in Tamil Nadu.',
    eligibility_summary = 'Max income ₹1,50,000; Min 60% or 6.0/10 CGPA; BC/BCM/MBC/DNC/SC/SCA/ST; Tamil Nadu; First Graduate = Yes.',
    instructions = 'Upload 10th, 12th, college marksheet, income certificate, community certificate, Aadhaar card, and First Graduate proof.',
    required_documents = 'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,COMMUNITY_CERTIFICATE,AADHAAR_CARD,FIRST_GRADUATE_CERTIFICATE',
    educational_qualification = 'Undergraduate',
    education_level = 'Undergraduate',
    eligible_courses = 'All',
    eligible_study_years = 'All',
    institution_types = 'All',
    min_percentage = 60.00, max_percentage = 100.00,
    min_cgpa = 6.00, max_cgpa = 10.00,
    min_income = 0.00, max_family_income = 150000.00,
    eligible_states = 'Tamil Nadu',
    eligible_categories = 'BC,BCM,MBC,MBC/DNC,SC,SCA,ST',
    eligible_gender = 'All',
    first_graduate_required = TRUE,
    rural_only = FALSE,
    minority_required = FALSE,
    application_start_date = DATE_SUB(CURDATE(), INTERVAL 10 DAY),
    application_deadline = DATE_ADD(CURDATE(), INTERVAL 12 DAY),
    live_status = 'CLOSING_SOON',
    is_published = TRUE,
    is_sample = TRUE
WHERE content_hash = 'sample-first-graduate-support-v1';

-- 3. Women in Technology Scholarship
UPDATE scholarships
SET title = 'Women in Technology Scholarship',
    provider_name = 'Future Women in Technology Foundation',
    provider_type = 'PRIVATE',
    category = 'Merit',
    amount_display = '₹75,000',
    amount_min = 75000.00,
    amount_max = 75000.00,
    description = 'Demo scholarship encouraging female undergraduate students in computing and technology degrees.',
    eligibility_summary = 'Max income ₹5,00,000; Min 75% or 7.5/10 CGPA; Female only; CSE/IT/AI&DS/ECE & related tech courses; All Indian states.',
    instructions = 'Upload 10th certificate, 12th certificate, college marksheet, income certificate, and Aadhaar card.',
    required_documents = 'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD',
    educational_qualification = 'Undergraduate Technology',
    education_level = 'Undergraduate',
    eligible_courses = 'CSE,IT,AI&DS,ECE,B.E,B.Tech,Computer Science,Information Technology,Artificial Intelligence',
    eligible_study_years = '1st Year,2nd Year,3rd Year,4th Year',
    institution_types = 'All',
    min_percentage = 75.00, max_percentage = 100.00,
    min_cgpa = 7.50, max_cgpa = 10.00,
    min_income = 0.00, max_family_income = 500000.00,
    eligible_states = 'All',
    eligible_categories = 'All',
    eligible_gender = 'Female',
    first_graduate_required = FALSE,
    rural_only = FALSE,
    minority_required = FALSE,
    application_start_date = DATE_SUB(CURDATE(), INTERVAL 12 DAY),
    application_deadline = DATE_ADD(CURDATE(), INTERVAL 25 DAY),
    live_status = 'CURRENTLY_OPEN',
    is_published = TRUE,
    is_sample = TRUE
WHERE content_hash = 'sample-women-in-stem-award-v1';

-- 4. SC/ST Higher Education Scholarship
UPDATE scholarships
SET title = 'SC/ST Higher Education Scholarship',
    provider_name = 'Inclusive Education Foundation',
    provider_type = 'PRIVATE',
    category = 'Community',
    amount_display = '₹65,000',
    amount_min = 65000.00,
    amount_max = 65000.00,
    description = 'Demo higher education grant for SC, SCA, and ST undergraduate students across India.',
    eligibility_summary = 'Max income ₹3,00,000; Min 50% or 5.0/10 CGPA; SC, SCA or ST only; All UG years; All Indian states.',
    instructions = 'Upload 10th, 12th, community certificate, income certificate, college marksheet, and Aadhaar card.',
    required_documents = 'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COMMUNITY_CERTIFICATE,INCOME_CERTIFICATE,COLLEGE_MARKSHEET,AADHAAR_CARD',
    educational_qualification = 'Undergraduate',
    education_level = 'Undergraduate',
    eligible_courses = 'All',
    eligible_study_years = 'All',
    institution_types = 'All',
    min_percentage = 50.00, max_percentage = 100.00,
    min_cgpa = 5.00, max_cgpa = 10.00,
    min_income = 0.00, max_family_income = 300000.00,
    eligible_states = 'All',
    eligible_categories = 'SC,SCA,ST',
    eligible_gender = 'All',
    first_graduate_required = FALSE,
    rural_only = FALSE,
    minority_required = FALSE,
    application_start_date = DATE_SUB(CURDATE(), INTERVAL 8 DAY),
    application_deadline = DATE_ADD(CURDATE(), INTERVAL 30 DAY),
    live_status = 'CURRENTLY_OPEN',
    is_published = TRUE,
    is_sample = TRUE
WHERE content_hash = 'sample-state-excellence-grant-v1';

-- Insert Scholarships 5 through 10
INSERT INTO scholarships (
    title, provider_name, provider_type, category, amount_display, amount_min, amount_max,
    description, eligibility_summary, instructions, required_documents, educational_qualification, education_level,
    eligible_courses, eligible_study_years, institution_types,
    min_percentage, max_percentage, min_cgpa, max_cgpa, min_income, max_family_income,
    eligible_states, eligible_categories, eligible_gender, first_graduate_required, rural_only, minority_required,
    application_start_date, application_deadline, is_official_domain, active, archived, live_status, is_published, is_externally_discovered, is_sample, content_hash
)
VALUES
    (
        'Engineering Academic Achievement Award',
        'National Engineering Development Trust',
        'PRIVATE', 'Merit', '₹1,00,000', 100000.00, 100000.00,
        'Demo high-merit engineering scholarship for top-performing 2nd, 3rd, and 4th year engineering undergraduates.',
        'Max income ₹8,00,000; Min 90% or 9.0/10 CGPA; Engineering degrees only; 2nd–4th Year; Govt or Private.',
        'Upload 10th, 12th, college marksheet, income certificate, and Aadhaar card.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD',
        'Undergraduate Engineering', 'Undergraduate',
        'B.E,B.Tech,CSE,IT,AI&DS,ECE,EEE,MECH,CIVIL,Engineering', '2nd Year,3rd Year,4th Year', 'Government,Private',
        90.00, 100.00, 9.00, 10.00, 0.00, 800000.00,
        'All', 'All', 'All', FALSE, FALSE, FALSE,
        DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY),
        FALSE, TRUE, FALSE, 'CLOSING_SOON', TRUE, FALSE, TRUE, 'demo-scholarship-5-eng-award'
    ),
    (
        'Rural Student Education Assistance',
        'Rural Education Support Foundation',
        'PRIVATE', 'Income', '₹35,000', 35000.00, 35000.00,
        'Demo assistance scheme supporting undergraduate students domiciled in rural areas of Tamil Nadu.',
        'Max income ₹2,00,000; Min 65% or 6.5/10 CGPA; Rural areas in Tamil Nadu; All UG years.',
        'Upload 10th, 12th, college marksheet, income certificate, Aadhaar card, and rural domicile proof.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD,DOMICILE_PROOF',
        'Undergraduate', 'Undergraduate',
        'All', 'All', 'All',
        65.00, 100.00, 6.50, 10.00, 0.00, 200000.00,
        'Tamil Nadu', 'All', 'All', FALSE, TRUE, FALSE,
        DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_ADD(CURDATE(), INTERVAL 26 DAY),
        FALSE, TRUE, FALSE, 'CURRENTLY_OPEN', TRUE, FALSE, TRUE, 'demo-scholarship-6-rural-aid'
    ),
    (
        'Minority Student Academic Support',
        'Inclusive Student Welfare Trust',
        'PRIVATE', 'Community', '₹45,000', 45000.00, 45000.00,
        'Demo academic scholarship for undergraduate students verified under minority status.',
        'Max income ₹4,00,000; Min 70% or 7.0/10 CGPA; Minority status required; All Indian states.',
        'Upload 10th, 12th, college marksheet, income certificate, Aadhaar card, and minority certificate.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD,MINORITY_CERTIFICATE',
        'Undergraduate', 'Undergraduate',
        'All', 'All', 'All',
        70.00, 100.00, 7.00, 10.00, 0.00, 400000.00,
        'All', 'All', 'All', FALSE, FALSE, TRUE,
        DATE_SUB(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 32 DAY),
        FALSE, TRUE, FALSE, 'CURRENTLY_OPEN', TRUE, FALSE, TRUE, 'demo-scholarship-7-minority'
    ),
    (
        'Low Income Student Assistance Scholarship',
        'Student Financial Assistance Council',
        'PRIVATE', 'Income', '₹55,000', 55000.00, 55000.00,
        'Demo need-based assistance for Tamil Nadu undergraduate students from households with annual income up to ₹75,000.',
        'Max income ₹75,000; Min 50% or 5.0/10 CGPA; Tamil Nadu; All UG years.',
        'Upload 10th, 12th, college marksheet, income certificate, and Aadhaar card.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD',
        'Undergraduate', 'Undergraduate',
        'All', 'All', 'All',
        50.00, 100.00, 5.00, 10.00, 0.00, 75000.00,
        'Tamil Nadu', 'All', 'All', FALSE, FALSE, FALSE,
        DATE_SUB(CURDATE(), INTERVAL 9 DAY), DATE_ADD(CURDATE(), INTERVAL 21 DAY),
        FALSE, TRUE, FALSE, 'CURRENTLY_OPEN', TRUE, FALSE, TRUE, 'demo-scholarship-8-low-income'
    ),
    (
        'Advanced Computing and AI Scholarship',
        'Digital Innovation Education Foundation',
        'PRIVATE', 'Merit', '₹85,000', 85000.00, 85000.00,
        'Demo scholarship for high-achieving 2nd–4th year computing and AI undergraduate students from eligible communities.',
        'Max income ₹6,00,000; Min 85% or 8.5/10 CGPA; BC/BCM/MBC/DNC/SC/SCA/ST; CSE/IT/AI&DS; 2nd–4th Year.',
        'Upload 10th, 12th, college marksheet, community certificate, income certificate, and Aadhaar card.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,COMMUNITY_CERTIFICATE,INCOME_CERTIFICATE,AADHAAR_CARD',
        'Undergraduate Computing', 'Undergraduate',
        'CSE,IT,AI&DS,B.Tech CSE,B.E CSE,Computer Science,Artificial Intelligence', '2nd Year,3rd Year,4th Year', 'All',
        85.00, 100.00, 8.50, 10.00, 0.00, 600000.00,
        'All', 'BC,BCM,MBC,MBC/DNC,SC,SCA,ST', 'All', FALSE, FALSE, FALSE,
        DATE_SUB(CURDATE(), INTERVAL 11 DAY), DATE_ADD(CURDATE(), INTERVAL 11 DAY),
        FALSE, TRUE, FALSE, 'CLOSING_SOON', TRUE, FALSE, TRUE, 'demo-scholarship-9-ai-computing'
    ),
    (
        'General Undergraduate Opportunity Scholarship',
        'National Student Opportunity Foundation',
        'PRIVATE', 'Merit', '₹30,000', 30000.00, 30000.00,
        'Demo general merit-cum-means scholarship open to undergraduate students across all Indian states.',
        'Max income ₹10,00,000; Min 65% or 6.5/10 CGPA; All communities; Any recognised UG course; All states.',
        'Upload 10th, 12th, college marksheet, income certificate, and Aadhaar card.',
        'TENTH_CERTIFICATE,TWELFTH_CERTIFICATE,COLLEGE_MARKSHEET,INCOME_CERTIFICATE,AADHAAR_CARD',
        'Undergraduate', 'Undergraduate',
        'All', 'All', 'All',
        65.00, 100.00, 6.50, 10.00, 0.00, 1000000.00,
        'All', 'All', 'All', FALSE, FALSE, FALSE,
        DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 45 DAY),
        FALSE, TRUE, FALSE, 'CURRENTLY_OPEN', TRUE, FALSE, TRUE, 'demo-scholarship-10-general-ug'
    )
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    min_percentage = VALUES(min_percentage),
    min_cgpa = VALUES(min_cgpa),
    max_family_income = VALUES(max_family_income),
    eligible_study_years = VALUES(eligible_study_years),
    institution_types = VALUES(institution_types),
    rural_only = VALUES(rural_only),
    minority_required = VALUES(minority_required),
    required_documents = VALUES(required_documents),
    application_start_date = VALUES(application_start_date),
    application_deadline = VALUES(application_deadline),
    live_status = VALUES(live_status);

INSERT INTO scholarship_verification (scholarship_id, verification_status, official_domain_verified, last_verified_at)
SELECT s.id, 'VERIFIED', s.is_official_domain, NOW()
FROM scholarships s
WHERE s.is_sample = TRUE
ON DUPLICATE KEY UPDATE verification_status = 'VERIFIED', last_verified_at = NOW();
