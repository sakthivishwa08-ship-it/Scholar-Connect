package com.scholarconnect.discovery;

import com.scholarconnect.common.UrlValidationService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ScholarshipParser {

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(₹|Rs\\.?|INR)\\s?[\\d,]+(?:\\s?(?:lakh|crore|per annum|/year|p\\.a\\.))?", Pattern.CASE_INSENSITIVE);
    private static final Pattern DATE_ISO_PATTERN = Pattern.compile("\\b(20\\d{2}-\\d{2}-\\d{2})\\b");
    private static final Pattern DATE_DMY_PATTERN = Pattern.compile("\\b(\\d{1,2}[-/]\\d{1,2}[-/]20\\d{2})\\b");
    private static final Pattern SCHOLARSHIP_KEYWORD = Pattern.compile("scholarship|fellowship|grant|stipend|vidya|merit|pragati|saksham|award|scheme", Pattern.CASE_INSENSITIVE);

    private final UrlValidationService urlValidationService;

    public ScholarshipParser(UrlValidationService urlValidationService) {
        this.urlValidationService = urlValidationService;
    }

    public List<DiscoveredScholarshipCandidate> parse(String content, String contentType, ScholarshipSource source) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        String type = source.getSourceType() == null ? "HTML" : source.getSourceType().toUpperCase(Locale.ROOT);
        boolean looksLikeXml = type.equals("RSS") || (contentType != null && contentType.toLowerCase(Locale.ROOT).contains("xml"))
                || content.trim().startsWith("<?xml") || content.contains("<rss") || content.contains("<feed");
        return looksLikeXml ? parseRssOrAtom(content, source) : parseHtml(content, source);
    }

    private List<DiscoveredScholarshipCandidate> parseRssOrAtom(String xml, ScholarshipSource source) {
        Document doc = Jsoup.parse(xml, source.getSourceUrl(), Parser.xmlParser());
        Elements items = doc.select("item, entry");
        List<DiscoveredScholarshipCandidate> results = new ArrayList<>();
        for (Element item : items) {
            String title = urlValidationService.sanitizePlainText(item.selectFirst("title") != null ? item.selectFirst("title").text() : "");
            if (title.isBlank()) continue;
            String link = extractFeedLink(item, source.getSourceUrl());
            String rawDesc = item.selectFirst("description, summary, content") != null
                    ? item.selectFirst("description, summary, content").text() : title;
            String cleanDesc = urlValidationService.sanitizePlainText(rawDesc);
            results.add(buildCandidate(title, cleanDesc, link, source));
        }
        return results;
    }

    private List<DiscoveredScholarshipCandidate> parseHtml(String html, ScholarshipSource source) {
        Document doc = Jsoup.parse(html, source.getSourceUrl());
        List<DiscoveredScholarshipCandidate> results = new ArrayList<>();
        Set<String> seenTitles = new HashSet<>();

        // Structured cards / tables / announcement links
        Elements anchors = doc.select("a[href]");
        for (Element linkEl : anchors) {
            String text = urlValidationService.sanitizePlainText(linkEl.text());
            if (text.length() < 8 || text.length() > 220) continue;
            if (!SCHOLARSHIP_KEYWORD.matcher(text).find()) continue;

            String href = linkEl.absUrl("href");
            String normalizedLink;
            try {
                normalizedLink = urlValidationService.validateAndNormalizeHttpUrl(href);
            } catch (Exception ex) {
                continue;
            }
            if (normalizedLink == null) continue;
            String key = text.toLowerCase(Locale.ROOT);
            if (!seenTitles.add(key)) continue;

            String parentContext = linkEl.parent() != null
                    ? urlValidationService.sanitizePlainText(linkEl.parent().text())
                    : text;
            String description = parentContext.length() > text.length() + 10 ? parentContext : text;
            results.add(buildCandidate(text, description, normalizedLink, source));
            if (results.size() >= 25) break;
        }
        return results;
    }

    private DiscoveredScholarshipCandidate buildCandidate(String title, String description, String link, ScholarshipSource source) {
        String amount = extractFirst(AMOUNT_PATTERN, description);
        LocalDate deadline = extractDate(description);
        boolean isOfficial = urlValidationService.isOfficialDomain(link);
        String officialUrl = isOfficial ? link : source.getOfficialWebsiteUrl();
        String referenceUrl = isOfficial ? source.getSourceUrl() : link;

        return new DiscoveredScholarshipCandidate(
                title,
                source.getName(),
                source.getProviderType(),
                inferCategory(title + " " + description),
                amount,
                description.length() > 1000 ? description.substring(0, 1000) : description,
                officialUrl,
                officialUrl,
                referenceUrl,
                deadline
        );
    }

    private String extractFeedLink(Element item, String baseUrl) {
        Element linkEl = item.selectFirst("link");
        if (linkEl == null) return baseUrl;
        String href = linkEl.hasAttr("href") ? linkEl.absUrl("href") : linkEl.text();
        try {
            String normalized = urlValidationService.validateAndNormalizeHttpUrl(href);
            return normalized != null ? normalized : baseUrl;
        } catch (Exception ex) {
            return baseUrl;
        }
    }

    private String extractFirst(Pattern pattern, String text) {
        if (text == null) return null;
        Matcher m = pattern.matcher(text);
        return m.find() ? m.group().trim() : null;
    }

    private LocalDate extractDate(String text) {
        if (text == null) return null;
        Matcher iso = DATE_ISO_PATTERN.matcher(text);
        if (iso.find()) {
            try {
                return LocalDate.parse(iso.group(1));
            } catch (DateTimeParseException ignored) {}
        }
        Matcher dmy = DATE_DMY_PATTERN.matcher(text);
        if (dmy.find()) {
            String candidate = dmy.group(1).replace('/', '-');
            for (String fmt : List.of("d-M-yyyy", "dd-MM-yyyy")) {
                try {
                    return LocalDate.parse(candidate, DateTimeFormatter.ofPattern(fmt));
                } catch (DateTimeParseException ignored) {}
            }
        }
        return null;
    }

    private String inferCategory(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("merit")) return "Merit";
        if (lower.contains("state")) return "State";
        if (lower.contains("income") || lower.contains("means")) return "Income";
        if (lower.contains("sc") || lower.contains("st") || lower.contains("obc") || lower.contains("minority")) return "Community";
        return "Government";
    }

    public record DiscoveredScholarshipCandidate(
            String title,
            String providerName,
            com.scholarconnect.scholarship.ProviderType providerType,
            String category,
            String amountDisplay,
            String description,
            String officialWebsiteUrl,
            String applicationPortalUrl,
            String sourceReferenceUrl,
            LocalDate extractedDeadline
    ) {}
}
