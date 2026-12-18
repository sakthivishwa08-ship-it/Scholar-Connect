package com.scholarconnect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarconnect.discovery.ScholarshipDiscoveryService;
import com.scholarconnect.discovery.ScholarshipParser;
import com.scholarconnect.discovery.ScholarshipSource;
import com.scholarconnect.discovery.ScholarshipSourceRepository;
import com.scholarconnect.notification.DeadlineReminderScheduler;
import com.scholarconnect.notification.EmailNotificationRepository;
import com.scholarconnect.scholarship.LiveStatus;
import com.scholarconnect.scholarship.ProviderType;
import com.scholarconnect.scholarship.Scholarship;
import com.scholarconnect.scholarship.ScholarshipRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ScholarConnectIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private ScholarshipDiscoveryService discoveryService;
    @Autowired private ScholarshipSourceRepository sourceRepository;
    @Autowired private ScholarshipRepository scholarshipRepository;
    @Autowired private DeadlineReminderScheduler deadlineReminderScheduler;
    @Autowired private EmailNotificationRepository emailNotificationRepository;

    @Test
    void endToEndEligibilityDocumentUploadTrackingAdminReviewAndSecurity() throws Exception {
        // 1. Health & Admin login
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@scholarconnect.demo\",\"password\":\"Admin@1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        String adminToken = objectMapper.readTree(adminLogin.getResponse().getContentAsString()).get("accessToken").asText();

        // 2. Register Student A (Tamil Nadu, Female, CGPA 8.5, Income 200000, CSE, 2nd Year)
        MvcResult regA = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName":"Kavya R",
                                  "email":"kavya.test@example.com",
                                  "password":"Password123",
                                  "mobileNumber":"9876543210",
                                  "preferredLanguage":"ta"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredLanguage").value("ta"))
                .andReturn();
        String studentAToken = objectMapper.readTree(regA.getResponse().getContentAsString()).get("accessToken").asText();

        // Register Student B for cross-student security isolation checks
        MvcResult regB = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName":"Arjun K",
                                  "email":"arjun.test@example.com",
                                  "password":"Password123",
                                  "mobileNumber":"9876543211",
                                  "preferredLanguage":"en"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String studentBToken = objectMapper.readTree(regB.getResponse().getContentAsString()).get("accessToken").asText();

        mockMvc.perform(put("/api/students/profile")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentName":"Kavya R",
                                  "gender":"Female",
                                  "community":"BC",
                                  "state":"Tamil Nadu",
                                  "educationLevel":"Undergraduate",
                                  "courseName":"B.Tech CSE",
                                  "currentYear":"2nd Year",
                                  "institutionType":"Private",
                                  "gradingSystem":"CGPA",
                                  "cgpa":8.5,
                                  "annualIncome":200000,
                                  "firstGraduate":"Yes",
                                  "preferredLanguage":"ta"
                                }
                                """))
                .andExpect(status().isOk());

        // 3. Admin creates an open scholarship with CGPA & Percentage thresholds and required documents
        LocalDate deadlineIn3Days = LocalDate.now().plusDays(3);
        String createPayload = """
                {
                  "title":"Tamil Nadu Merit Excellence Scholarship",
                  "providerName":"Tamil Nadu Education Foundation",
                  "providerType":"PRIVATE",
                  "category":"Merit",
                  "amountDisplay":"₹50,000",
                  "description":"Demo scholarship for meritorious students in Tamil Nadu.",
                  "eligibilitySummary":"Max income ₹2,50,000; Min 80%% or 8.0/10 CGPA.",
                  "requiredDocuments":["TENTH_CERTIFICATE","TWELFTH_CERTIFICATE","COLLEGE_MARKSHEET","INCOME_CERTIFICATE","AADHAAR_CARD"],
                  "officialWebsiteUrl":"https://scholarships.gov.in/",
                  "applicationPortalUrl":"https://scholarships.gov.in/",
                  "educationLevel":"Undergraduate",
                  "eligibleCourses":"All",
                  "eligibleStudyYears":"1st Year,2nd Year,3rd Year",
                  "institutionTypes":"Government,Private",
                  "minPercentage":80,
                  "minCgpa":8.0,
                  "maxFamilyIncome":250000,
                  "eligibleStates":"Tamil Nadu",
                  "eligibleCategories":"All",
                  "eligibleGender":"All",
                  "applicationStartDate":"%s",
                  "applicationDeadline":"%s",
                  "active":true,
                  "archived":false,
                  "datesVerified":true,
                  "published":true
                }
                """.formatted(LocalDate.now().minusDays(10), deadlineIn3Days);

        MvcResult createdSchol = mockMvc.perform(post("/api/admin/scholarships")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.liveStatus").value("CLOSING_SOON"))
                .andReturn();
        long scholarshipId = objectMapper.readTree(createdSchol.getResponse().getContentAsString()).get("id").asLong();

        // 4. Add Tamil translation & check fallback for Malayalam
        mockMvc.perform(post("/api/admin/scholarships/" + scholarshipId + "/translations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "languageCode":"ta",
                                  "title":"தமிழ்நாடு தகுதி உதவித்தொகை",
                                  "description":"தகுதியான மாணவர்களுக்கான நிதியுதவி.",
                                  "eligibility":"குறைந்தபட்சம் 8.0 CGPA.",
                                  "reviewed":true
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/scholarships/" + scholarshipId).param("lang", "ta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("தமிழ்நாடு தகுதி உதவித்தொகை"))
                .andExpect(jsonPath("$.translationFallbackUsed").value(false));

        mockMvc.perform(get("/api/scholarships/" + scholarshipId).param("lang", "ml"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.translationFallbackUsed").value(true));

        // 5. Scenario A: Eligibility check evaluates CGPA 8.5 >= 8.0 and income 200000 <= 250000
        mockMvc.perform(post("/api/eligibility/check").param("lang", "ta")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eligibleCount").value(1))
                .andExpect(jsonPath("$.recommendations[0].scholarship.id").value(scholarshipId));

        // 6. Scenario B: Create Draft, reject invalid file type, upload required documents, submit
        MvcResult draftRes = mockMvc.perform(post("/api/applications/draft/" + scholarshipId)
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andReturn();
        long appId = objectMapper.readTree(draftRes.getResponse().getContentAsString()).get("id").asLong();

        MockMultipartFile invalidFile = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "bad".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/applications/" + appId + "/documents")
                        .file(invalidFile)
                        .param("documentType", "AADHAAR_CARD")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isBadRequest());

        for (String docType : new String[]{"TENTH_CERTIFICATE", "TWELFTH_CERTIFICATE", "COLLEGE_MARKSHEET", "INCOME_CERTIFICATE", "AADHAAR_CARD"}) {
            MockMultipartFile pdf = new MockMultipartFile("file", docType.toLowerCase() + ".pdf", "application/pdf", ("Sample " + docType).getBytes(StandardCharsets.UTF_8));
            mockMvc.perform(multipart("/api/applications/" + appId + "/documents")
                            .file(pdf)
                            .param("documentType", docType)
                            .header("Authorization", "Bearer " + studentAToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.verificationStatus").value("UPLOADED"));
        }

        mockMvc.perform(post("/api/applications/" + appId + "/submit")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notes\":\"All certificates attached\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        // Duplicate submission must be blocked
        mockMvc.perform(post("/api/applications/" + appId + "/submit")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isBadRequest());

        // 7. Scenario E: Student B cannot read Student A's application or documents; Student cannot call admin APIs
        mockMvc.perform(get("/api/applications/" + appId)
                        .header("Authorization", "Bearer " + studentBToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/applications")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isForbidden());

        // 8. Scenario D: Admin reviews, moves to UNDER_REVIEW, requests additional doc, student uploads, admin approves
        mockMvc.perform(put("/api/admin/applications/" + appId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\",\"remarks\":\"Started initial review\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(post("/api/admin/applications/" + appId + "/request-documents")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestedDocumentTypes\":\"INCOME_CERTIFICATE\",\"remarks\":\"Please re-upload clearer scan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ADDITIONAL_DOCUMENTS_REQUIRED"));

        MockMultipartFile updatedIncome = new MockMultipartFile("file", "income_clear.png", "image/png", new byte[]{1, 2, 3, 4});
        mockMvc.perform(multipart("/api/applications/" + appId + "/documents")
                        .file(updatedIncome)
                        .param("documentType", "INCOME_CERTIFICATE")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk());

        // Rejecting without reason must fail
        mockMvc.perform(put("/api/admin/applications/" + appId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/admin/applications/" + appId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"remarks\":\"Verified and approved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // 9. Discovery deduplication & deadline reminder deduplication
        ScholarshipSource source = new ScholarshipSource();
        source.setName("UGC Portal");
        source.setSourceUrl("https://www.ugc.gov.in/Scholarships");
        source.setOfficialWebsiteUrl("https://www.ugc.gov.in/Scholarships");
        source.setProviderType(ProviderType.GOVERNMENT);
        source = sourceRepository.save(source);

        var candidate = new ScholarshipParser.DiscoveredScholarshipCandidate(
                "UGC Ishan Uday Scholarship",
                "UGC Portal",
                ProviderType.GOVERNMENT,
                "Merit",
                "₹54,000",
                "Scholarship for students from North Eastern Region.",
                "https://www.ugc.gov.in/Scholarships",
                "https://scholarships.gov.in/",
                "https://www.ugc.gov.in/Scholarships",
                null
        );
        assertEquals(ScholarshipDiscoveryService.SaveOutcome.CREATED, discoveryService.upsertDiscoveredCandidate(candidate, source));
        assertEquals(ScholarshipDiscoveryService.SaveOutcome.DUPLICATE, discoveryService.upsertDiscoveredCandidate(candidate, source));

        long beforeCount = emailNotificationRepository.count();
        deadlineReminderScheduler.sendScheduledDeadlineReminders();
        long afterFirstRun = emailNotificationRepository.count();
        deadlineReminderScheduler.sendScheduledDeadlineReminders();
        assertEquals(afterFirstRun, emailNotificationRepository.count());
        assertTrue(afterFirstRun >= beforeCount);

        Scholarship discovered = scholarshipRepository.findAll().stream()
                .filter(s -> s.getTitle().equals("UGC Ishan Uday Scholarship"))
                .findFirst().orElseThrow();
        assertFalse(discovered.isPublished());
        assertEquals(LiveStatus.VERIFICATION_REQUIRED, discovered.getLiveStatus());
    }

    @Test
    void adminSignupRoleIsolationFeedbackPortalsAndControls() throws Exception {
        // 1. Admin registration fails with invalid invitation code
        mockMvc.perform(post("/api/auth/admin/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName":"Fake Admin",
                                  "email":"fake.admin@example.com",
                                  "mobileNumber":"9876500001",
                                  "username":"fakeadmin1",
                                  "password":"Password123",
                                  "confirmPassword":"Password123",
                                  "invitationCode":"WRONG-CODE",
                                  "preferredLanguage":"en"
                                }
                                """))
                .andExpect(status().is4xxClientError());

        // 2. Admin registration succeeds with valid server-side invitation code
        MvcResult newAdminRes = mockMvc.perform(post("/api/auth/admin/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName":"Priya Admin",
                                  "email":"priya.admin@example.com",
                                  "mobileNumber":"9876500002",
                                  "username":"priya_admin",
                                  "password":"Password123",
                                  "confirmPassword":"Password123",
                                  "invitationCode":"TEST-ADMIN-CODE-2026",
                                  "preferredLanguage":"en"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        String newAdminToken = objectMapper.readTree(newAdminRes.getResponse().getContentAsString()).get("accessToken").asText();

        // 3. Register Student and enforce strict portal role isolation on login & endpoints
        MvcResult studentRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName":"Neha Student",
                                  "email":"neha.feedback@example.com",
                                  "password":"Password123",
                                  "mobileNumber":"9876500003",
                                  "preferredLanguage":"en"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String studentToken = objectMapper.readTree(studentRes.getResponse().getContentAsString()).get("accessToken").asText();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"neha.feedback@example.com\",\"password\":\"Password123\",\"expectedRole\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"priya.admin@example.com\",\"password\":\"Password123\",\"expectedRole\":\"STUDENT\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/feedback")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // 4. External portals endpoint marks THIRD_PARTY as External Discovery Portal
        ScholarshipSource thirdParty = new ScholarshipSource();
        thirdParty.setName("Buddy4Study");
        thirdParty.setSourceUrl("https://www.buddy4study.com/");
        thirdParty.setOfficialWebsiteUrl("https://www.buddy4study.com/");
        thirdParty.setProviderType(ProviderType.THIRD_PARTY);
        sourceRepository.save(thirdParty);

        mockMvc.perform(get("/api/scholarships/external-portals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='Buddy4Study')].sourceTypeLabel").value("External Discovery Portal"));

        // 5. Student submits feedback -> Admin responds -> Email logged & dashboard counts updated
        MvcResult fbRes = mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category":"Application Process",
                                  "subject":"Great portal navigation",
                                  "message":"Dark mode and language switcher are very helpful.",
                                  "rating":5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();
        long feedbackId = objectMapper.readTree(fbRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/admin/feedback/" + feedbackId)
                        .header("Authorization", "Bearer " + newAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"adminResponse\":\"Thank you for your feedback!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.adminResponse").value("Thank you for your feedback!"));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + newAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedbackCount").isNumber())
                .andExpect(jsonPath("$.applicationsApproved").isNumber());

        mockMvc.perform(get("/api/admin/email-status")
                        .header("Authorization", "Bearer " + newAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mailEnabled").isBoolean());
    }
}
