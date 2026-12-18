package com.scholarconnect.discovery;

import com.scholarconnect.common.UrlValidationService;
import com.scholarconnect.scholarship.ProviderType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipParserTest {

    private final ScholarshipParser parser = new ScholarshipParser(new UrlValidationService());

    @Test
    void parsesRssFeedAndSanitizesContent() {
        ScholarshipSource source = new ScholarshipSource();
        source.setName("National Portal");
        source.setSourceType("RSS");
        source.setSourceUrl("https://scholarships.gov.in/rss.xml");
        source.setOfficialWebsiteUrl("https://scholarships.gov.in/");
        source.setProviderType(ProviderType.GOVERNMENT);

        String rss = """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0">
                  <channel>
                    <item>
                      <title>Central Merit Scholarship 2026</title>
                      <link>https://scholarships.gov.in/schemes/central-merit</link>
                      <description>&lt;script&gt;evil()&lt;/script&gt;Award Rs. 50,000 deadline 2026-11-30 for undergraduate students.</description>
                    </item>
                  </channel>
                </rss>
                """;

        List<ScholarshipParser.DiscoveredScholarshipCandidate> candidates = parser.parse(rss, "application/rss+xml", source);
        assertEquals(1, candidates.size());
        ScholarshipParser.DiscoveredScholarshipCandidate first = candidates.get(0);
        assertEquals("Central Merit Scholarship 2026", first.title());
        assertFalse(first.description().contains("<script>"));
        assertEquals("https://scholarships.gov.in/schemes/central-merit", first.officialWebsiteUrl());
        assertNotNull(first.extractedDeadline());
    }
}
