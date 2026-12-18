package com.scholarconnect.config;

import com.scholarconnect.entity.Scholarship;
import com.scholarconnect.repository.ScholarshipRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DemoDataSeeder {
    @Bean
    public CommandLineRunner seedScholarships(ScholarshipRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                repository.findAll().forEach(scholarship -> {
                    if (scholarship.isPublished() == null) scholarship.setPublished(true);
                    if (scholarship.isActive() == null) scholarship.setActive(true);
                    if (scholarship.getRequiredDocuments() == null) scholarship.setRequiredDocuments("Mark Sheet,Income Certificate,Identity Proof");
                    if (scholarship.getDeadline() == null || scholarship.getDeadline().isBefore(java.time.LocalDate.now())) {
                        scholarship.setDeadline(java.time.LocalDate.of(2027, 3, 31));
                    }
                    repository.save(scholarship);
                });
                return;
            }
            repository.save(s("National Merit Scholarship", "Central Government", "For high-performing undergraduate students.", "50000", "2027-03-31", "Merit", "60000", "60", "All Communities", "Undergraduate", "B.E. Computer Science and Engineering|B.Tech|B.E", "2nd Year|3rd Year|4th Year", "Government|Private|Deemed", "All India"));
            repository.save(s("Tamil Nadu BC Education Grant", "State Higher Education Dept.", "Support for BC-category students in Tamil Nadu.", "35000", "2027-04-15", "Community", "60000", "70", "BC|BCM|MBC / DNC", "Undergraduate", "B.E. Computer Science and Engineering|B.Tech|B.E", "1st Year|2nd Year|3rd Year|4th Year", "Government|Private|Deemed", "Tamil Nadu"));
            repository.save(s("Women in STEM Award", "EduRise Foundation", "Supports women pursuing engineering and STEM degrees.", "75000", "2027-02-15", "Private", "400000", "70", "All Communities", "Undergraduate", "B.E. Computer Science and Engineering|B.Tech|Engineering", "1st Year|2nd Year|3rd Year|4th Year", "Government|Private|Deemed", "All India"));
            repository.save(s("SC/SCA/ST Rural Support", "Community Education Trust", "Support for eligible rural community students.", "40000", "2027-05-05", "Community", "30000", "60", "SC|SCA|ST", "Undergraduate", "All", "1st Year|2nd Year|3rd Year|4th Year", "Government|Private|Deemed", "Tamil Nadu|All India"));
            repository.save(s("Low Income Talent Fellowship", "National Youth Foundation", "Financial aid for students from low-income families.", "60000", "2027-05-12", "Income", "30000", "80", "All Communities", "Undergraduate", "All", "1st Year|2nd Year|3rd Year|4th Year", "All", "All India"));
        };
    }

    private Scholarship s(String name, String provider, String description, String amount, String deadline,
                         String category, String maxIncome, String minMarks, String communities,
                         String education, String courses, String years, String institutions, String states) {
        Scholarship scholarship = new Scholarship();
        scholarship.setName(name);
        scholarship.setProvider(provider);
        scholarship.setDescription(description);
        scholarship.setAmount(new BigDecimal(amount));
        scholarship.setStartDate(LocalDate.of(2026, 8, 1));
        scholarship.setDeadline(LocalDate.parse(deadline));
        scholarship.setCategory(category);
        scholarship.setStatus("Active");
        scholarship.setPublished(true);
        scholarship.setActive(true);
        scholarship.setRequiredDocuments("Mark Sheet,Income Certificate,Identity Proof");
        scholarship.setAcceptedGradingSystem("Percentage|CGPA");
        scholarship.setMaxCgpaScale(new BigDecimal("10"));
        scholarship.setCgpaConversionRule("CGPA-10-TO-PERCENTAGE-MULTIPLY-10");
        scholarship.setDepartment("Computer Science and Engineering|All");
        scholarship.setMaxFamilyIncome(new BigDecimal(maxIncome));
        scholarship.setMinAcademicMarks(new BigDecimal(minMarks));
        scholarship.setEligibleCommunities(communities);
        scholarship.setEligibleEducationLevels(education);
        scholarship.setEligibleCourses(courses);
        scholarship.setEligibleYears(years);
        scholarship.setEligibleInstitutionTypes(institutions);
        scholarship.setEligibleStates(states);
        return scholarship;
    }
}
