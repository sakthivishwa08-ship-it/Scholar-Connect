CREATE DATABASE IF NOT EXISTS scholar_connect;
USE scholar_connect;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL UNIQUE,
    full_name VARCHAR(150),
    date_of_birth DATE,
    gender VARCHAR(20),
    community_category VARCHAR(20),
    nationality VARCHAR(50),
    mobile_number VARCHAR(15),
    state_of_domicile VARCHAR(50),
    district VARCHAR(100),
    education_level VARCHAR(50),
    college_name VARCHAR(200),
    institution_type VARCHAR(50),
    degree_course VARCHAR(200),
    department VARCHAR(150),
    year_of_study VARCHAR(20),
    grading_system VARCHAR(20),
    academic_marks DECIMAL(7,2),
    max_cgpa_scale DECIMAL(5,2),
    annual_family_income DECIMAL(12,2),
    documents_json TEXT,
    profile_completion INT,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS scholarships (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    provider VARCHAR(150),
    description TEXT,
    amount DECIMAL(12,2),
    start_date DATE,
    deadline DATE,
    category VARCHAR(50),
    status VARCHAR(20),
    published BOOLEAN DEFAULT TRUE,
    active BOOLEAN DEFAULT TRUE,
    max_family_income DECIMAL(12,2),
    min_academic_marks DECIMAL(7,2),
    eligible_communities VARCHAR(500),
    eligible_education_levels VARCHAR(500),
    eligible_courses VARCHAR(1000),
    eligible_years VARCHAR(500),
    eligible_institution_types VARCHAR(500),
    eligible_states VARCHAR(1000),
    department VARCHAR(500),
    required_documents VARCHAR(500),
    accepted_grading_system VARCHAR(500),
    max_cgpa_scale DECIMAL(5,2),
    cgpa_conversion_rule VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS saved_scholarships (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_email VARCHAR(150) NOT NULL,
    scholarship_id BIGINT NOT NULL,
    saved_at DATETIME,
    UNIQUE KEY uq_saved (student_email, scholarship_id)
);

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_email VARCHAR(150) NOT NULL,
    scholarship_id BIGINT NOT NULL,
    status VARCHAR(30),
    submitted_data_json TEXT,
    applied_at DATETIME,
    updated_at DATETIME,
    UNIQUE KEY uq_application (student_email, scholarship_id)
);
