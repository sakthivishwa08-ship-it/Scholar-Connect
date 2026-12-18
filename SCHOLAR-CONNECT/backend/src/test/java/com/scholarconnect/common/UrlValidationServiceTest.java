package com.scholarconnect.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UrlValidationServiceTest {

    private final UrlValidationService service = new UrlValidationService();

    @Test
    void acceptsValidOfficialAndPrivateUrls() {
        assertEquals("https://scholarships.gov.in/", service.validateAndNormalizeHttpUrl("https://scholarships.gov.in/"));
        assertEquals("https://www.aicte-india.org/schemes", service.validateAndNormalizeHttpUrl("https://www.aicte-india.org/schemes"));
        assertTrue(service.isOfficialDomain("https://scholarships.gov.in/"));
    }

    @Test
    void distinguishesOfficialDomainsFromThirdParty() {
        assertTrue(service.isOfficialDomain("https://scholarships.gov.in/"));
        assertTrue(service.isOfficialDomain("https://ugc.ac.in/Scholarships"));
        assertFalse(service.isOfficialDomain("https://example-blog.com/scholarship-news"));
    }

    @Test
    void rejectsUnsafeOrLocalUrls() {
        assertThrows(IllegalArgumentException.class, () -> service.validateAndNormalizeHttpUrl("javascript:alert(1)"));
        assertThrows(IllegalArgumentException.class, () -> service.validateAndNormalizeHttpUrl("http://localhost:8080/admin"));
        assertThrows(IllegalArgumentException.class, () -> service.validateAndNormalizeHttpUrl("http://127.0.0.1/internal"));
    }

    @Test
    void sanitizesInjectedHtml() {
        String clean = service.sanitizePlainText("<script>alert('xss')</script>National <b>Merit</b> Award");
        assertEquals("National Merit Award", clean);
    }
}
