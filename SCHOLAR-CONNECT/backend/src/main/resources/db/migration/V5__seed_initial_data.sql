-- Seed default eligibility criteria
INSERT INTO eligibility_criteria (name, min_percentage, max_family_income, eligible_communities, eligible_courses, eligible_study_years, min_age)
SELECT 'Default Merit & Means Criteria', 60.00, 300000.00, 'All', 'B.E,B.Tech,B.Sc,B.Com,B.A', '1st to 4th year', 17
WHERE NOT EXISTS (SELECT 1 FROM eligibility_criteria);

-- Seed real external scholarship portals & public reference sources
INSERT INTO scholarship_sources (name, source_type, source_url, official_website_url, provider_type, active, robots_respected, rate_limit_ms)
VALUES
    ('National Scholarship Portal (NSP)', 'HTML', 'https://scholarships.gov.in/', 'https://scholarships.gov.in/', 'GOVERNMENT', TRUE, TRUE, 2000),
    ('Ministry of Education - Scholarships', 'HTML', 'https://www.education.gov.in/scholarships', 'https://www.education.gov.in/scholarships', 'GOVERNMENT', TRUE, TRUE, 2000),
    ('UGC Scholarships & Fellowships', 'HTML', 'https://www.ugc.gov.in/Scholarships', 'https://www.ugc.gov.in/Scholarships', 'GOVERNMENT', TRUE, TRUE, 2000),
    ('AICTE Student Development Schemes', 'HTML', 'https://www.aicte-india.org/schemes/students-development-schemes', 'https://www.aicte-india.org/schemes/students-development-schemes', 'GOVERNMENT', TRUE, TRUE, 2000),
    ('Vidya Lakshmi Portal', 'HTML', 'https://www.vidyalakshmi.co.in/Students/', 'https://www.vidyalakshmi.co.in/Students/', 'GOVERNMENT', TRUE, TRUE, 2000)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Seed sample scholarships (clearly flagged is_sample = TRUE; real URLs only where official portal is genuine)
INSERT INTO scholarships (
    title, provider_name, provider_type, category, amount_display, amount_min, amount_max,
    description, eligibility_summary, instructions, educational_qualification, education_level,
    eligible_courses, min_percentage, max_family_income, eligible_states, eligible_categories,
    eligible_gender, first_graduate_required, application_start_date, application_deadline,
    official_website_url, application_portal_url, source_reference_url, is_official_domain,
    active, live_status, is_published, is_externally_discovered, is_sample, content_hash
)
VALUES
    (
        'National Merit Scholarship (Sample)',
        'Central Government (Sample)',
        'GOVERNMENT',
        'Merit',
        '₹50,000',
        50000.00,
        50000.00,
        'Sample record for high-performing undergraduate students from families with demonstrated financial need.',
        'Minimum 80% marks in previous qualifying exam; annual family income up to ₹3,00,000.',
        'Verify official scheme guidelines and submit supporting marksheets and income certificate on the official portal.',
        'Undergraduate',
        'Undergraduate',
        'B.E,B.Tech,B.Sc,B.Com,B.A',
        80.00,
        300000.00,
        'All',
        'All',
        'All',
        FALSE,
        NULL,
        NULL,
        'https://scholarships.gov.in/',
        'https://scholarships.gov.in/',
        'https://scholarships.gov.in/',
        TRUE,
        TRUE,
        'VERIFICATION_REQUIRED',
        TRUE,
        FALSE,
        TRUE,
        'sample-national-merit-scholarship-v1'
    ),
    (
        'Women in STEM Award (Sample)',
        'EduRise Foundation (Sample)',
        'PRIVATE',
        'Private',
        '₹75,000',
        75000.00,
        75000.00,
        'Sample record supporting women pursuing science, technology, engineering, or mathematics degrees.',
        'Female students with minimum 70% marks and annual family income up to ₹4,00,000 in STEM courses.',
        'Check provider announcement and attach bonafide certificate and academic transcripts.',
        'Undergraduate STEM',
        'Undergraduate',
        'B.E,B.Tech,B.Sc,BCA,MCA',
        70.00,
        400000.00,
        'All',
        'All',
        'Female',
        FALSE,
        NULL,
        NULL,
        NULL,
        NULL,
        NULL,
        FALSE,
        TRUE,
        'VERIFICATION_REQUIRED',
        TRUE,
        FALSE,
        TRUE,
        'sample-women-in-stem-award-v1'
    ),
    (
        'State Excellence Grant (Sample)',
        'State Higher Education Dept. (Sample)',
        'GOVERNMENT',
        'State',
        '₹35,000',
        35000.00,
        35000.00,
        'Sample record providing academic support for students enrolled in recognized state institutions.',
        'Minimum 65% marks and annual family income up to ₹5,00,000.',
        'Submit residence/domicile certificate and institution verification through your state portal.',
        'Undergraduate / Diploma',
        'Undergraduate',
        'All',
        65.00,
        500000.00,
        'All',
        'All',
        'All',
        FALSE,
        NULL,
        NULL,
        NULL,
        NULL,
        NULL,
        FALSE,
        TRUE,
        'VERIFICATION_REQUIRED',
        TRUE,
        FALSE,
        TRUE,
        'sample-state-excellence-grant-v1'
    ),
    (
        'First Graduate Support (Sample)',
        'Community Education Trust (Sample)',
        'PRIVATE',
        'Community',
        '₹40,000',
        40000.00,
        40000.00,
        'Sample record for first-generation graduates whose annual family income is below ₹3 lakh.',
        'First-graduate status required, minimum 60% marks, annual family income up to ₹3,00,000.',
        'Keep First Graduate Certificate, Aadhaar, and income certificate ready.',
        'Undergraduate',
        'Undergraduate',
        'All',
        60.00,
        300000.00,
        'All',
        'All',
        'All',
        TRUE,
        NULL,
        NULL,
        NULL,
        NULL,
        NULL,
        FALSE,
        TRUE,
        'VERIFICATION_REQUIRED',
        TRUE,
        FALSE,
        TRUE,
        'sample-first-graduate-support-v1'
    )
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- Seed reviewed multilingual translations for sample scholarships (ta, hi, te, ml, kn)
INSERT INTO scholarship_translations (scholarship_id, language_code, title, description, eligibility, instructions, is_reviewed, translation_source)
SELECT s.id, 'ta', 'தேசிய தகுதி உதவித்தொகை (மாதிரி)', 'குடும்ப வருமானம் குறைந்த சிறந்த இளங்கலை மாணவர்களுக்கான மாதிரி நிதியுதவி.', 'குறைந்தபட்சம் 80% மதிப்பெண்கள்; ஆண்டு குடும்ப வருமானம் ₹3,00,000 வரை.', 'அதிகாரப்பூர்வ இணையதளத்தில் விதிகளைச் சரிபார்த்து மதிப்பெண் சான்றிதழ் மற்றும் வருமானச் சான்றிதழை சமர்ப்பிக்கவும்.', TRUE, 'REVIEWED'
FROM scholarships s WHERE s.content_hash = 'sample-national-merit-scholarship-v1'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO scholarship_translations (scholarship_id, language_code, title, description, eligibility, instructions, is_reviewed, translation_source)
SELECT s.id, 'hi', 'राष्ट्रीय मेधा छात्रवृत्ति (नमूना)', 'आर्थिक रूप से कमजोर परिवारों के मेधावी स्नातक छात्रों के लिए नमूना वित्तीय सहायता।', 'न्यूनतम 80% अंक; वार्षिक पारिवारिक आय ₹3,00,000 तक।', 'आधिकारिक पोर्टल पर दिशानिर्देश जांचें और अंकसूची तथा आय प्रमाणपत्र संलग्न करें।', TRUE, 'REVIEWED'
FROM scholarships s WHERE s.content_hash = 'sample-national-merit-scholarship-v1'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO scholarship_translations (scholarship_id, language_code, title, description, eligibility, instructions, is_reviewed, translation_source)
SELECT s.id, 'te', 'జాతీయ ప్రతిభా ఉపకారవేతనం (నమూనా)', 'ఆర్థిక అవసరాలు ఉన్న ప్రతిభావంతులైన డిగ్రీ విద్యార్థుల కోసం నమూనా ఆర్థిక సహాయం.', 'కనీసం 80% మార్కులు; వార్షిక కుటుంబ ఆదాయం ₹3,00,000 వరకు.', 'అధికారిక పోర్టల్‌లో మార్గదర్శకాలను పరిశీలించి మార్కుల జాబితా మరియు ఆదాయ ధ్రువీకరణ పత్రాన్ని సమర్పించండి.', TRUE, 'REVIEWED'
FROM scholarships s WHERE s.content_hash = 'sample-national-merit-scholarship-v1'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO scholarship_translations (scholarship_id, language_code, title, description, eligibility, instructions, is_reviewed, translation_source)
SELECT s.id, 'ml', 'ദേശീയ മെറിറ്റ് സ്കോളർഷിപ്പ് (മാതൃക)', 'സാമ്പത്തിക സഹായം ആവശ്യമുള്ള മികച്ച ബിരുദ വിദ്യാർത്ഥികൾക്കുള്ള മാതൃകാ സ്കോളർഷിപ്പ്.', 'കുറഞ്ഞത് 80% മാർക്ക്; വാർഷിക കുടുംബ വരുമാനം ₹3,00,000 വരെ.', 'ഔദ്യോഗിക പോർട്ടലിൽ മാർഗ്ഗനിർദ്ദേശങ്ങൾ പരിശോധിച്ച് മാർക്ക് ലിസ്റ്റും വരുമാന സർട്ടിഫിക്കറ്റും സമർപ്പിക്കുക.', TRUE, 'REVIEWED'
FROM scholarships s WHERE s.content_hash = 'sample-national-merit-scholarship-v1'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO scholarship_translations (scholarship_id, language_code, title, description, eligibility, instructions, is_reviewed, translation_source)
SELECT s.id, 'kn', 'ರಾಷ್ಟ್ರೀಯ ಪ್ರತಿಭಾ ವಿದ್ಯಾರ್ಥಿವೇತನ (ಮಾದರಿ)', 'ಆರ್ಥಿಕ ನೆರವಿನ ಅಗತ್ಯವಿರುವ ಪ್ರತಿಭಾವಂತ ಪದವಿ ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಮಾದರಿ ಆರ್ಥಿಕ ಸಹಾಯ.', 'ಕನಿಷ್ಠ 80% ಅಂಕಗಳು; ವಾರ್ಷಿಕ ಕುಟುಂಬ ಆದಾಯ ₹3,00,000 ವರೆಗೆ.', 'ಅಧಿಕೃತ ಪೋರ್ಟಲ್‌ನಲ್ಲಿ ನಿಯಮಗಳನ್ನು ಪರಿಶೀಲಿಸಿ ಅಂಕಪಟ್ಟಿ ಮತ್ತು ಆದಾಯ ಪ್ರಮಾಣಪತ್ರವನ್ನು ಸಲ್ಲಿಸಿ.', TRUE, 'REVIEWED'
FROM scholarships s WHERE s.content_hash = 'sample-national-merit-scholarship-v1'
ON DUPLICATE KEY UPDATE title = VALUES(title);
