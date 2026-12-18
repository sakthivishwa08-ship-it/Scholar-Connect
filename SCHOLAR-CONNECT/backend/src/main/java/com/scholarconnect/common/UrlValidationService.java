package com.scholarconnect.common;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;

@Service
public class UrlValidationService {

    private static final List<String> OFFICIAL_DOMAIN_SUFFIXES = List.of(
            ".gov.in", ".nic.in", ".gov", ".ac.in", ".edu.in", ".edu", ".org.in"
    );

    public String validateAndNormalizeHttpUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return null;
        }
        String trimmed = rawUrl.trim();
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException("Invalid URL syntax: " + trimmed);
        }

        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new IllegalArgumentException("Only HTTP and HTTPS URLs are permitted.");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("URL must include a valid host.");
        }
        String lowerHost = host.toLowerCase(Locale.ROOT);
        if (lowerHost.equals("localhost") || lowerHost.endsWith(".local") || lowerHost.equals("127.0.0.1") || lowerHost.equals("::1")) {
            throw new IllegalArgumentException("Local or internal host URLs are not permitted.");
        }

        try {
            InetAddress address = InetAddress.getByName(lowerHost);
            if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress() || address.isSiteLocalAddress()) {
                throw new IllegalArgumentException("Private or internal network URLs are not permitted.");
            }
        } catch (Exception ignored) {
            // Host may not resolve in offline environments; syntax & scheme checks still apply.
        }

        return uri.toASCIIString();
    }

    public boolean isOfficialDomain(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        try {
            String host = new URI(url.trim()).getHost();
            if (host == null) {
                return false;
            }
            String lower = host.toLowerCase(Locale.ROOT);
            return OFFICIAL_DOMAIN_SUFFIXES.stream().anyMatch(lower::endsWith);
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    public String sanitizePlainText(String input) {
        if (input == null) {
            return null;
        }
        String cleaned = Jsoup.clean(input, Safelist.none());
        return cleaned.replaceAll("\\s+", " ").trim();
    }
}
