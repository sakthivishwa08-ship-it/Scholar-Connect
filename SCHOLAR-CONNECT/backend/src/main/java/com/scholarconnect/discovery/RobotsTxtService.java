package com.scholarconnect.discovery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RobotsTxtService {

    private static final Logger log = LoggerFactory.getLogger(RobotsTxtService.class);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final Map<String, List<String>> disallowCache = new ConcurrentHashMap<>();
    private final Map<String, Long> lastRequestAt = new ConcurrentHashMap<>();

    @Value("${app.discovery.user-agent:ScholarConnectBot/1.0}")
    private String userAgent;

    public boolean isPathAllowed(String targetUrl) {
        try {
            URI uri = URI.create(targetUrl);
            String base = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() > 0 ? ":" + uri.getPort() : "");
            List<String> disallowed = disallowCache.computeIfAbsent(base, this::fetchDisallowedPaths);
            String path = (uri.getRawPath() == null || uri.getRawPath().isEmpty()) ? "/" : uri.getRawPath();
            for (String rule : disallowed) {
                if (rule.equals("/") || (!rule.isEmpty() && path.startsWith(rule))) {
                    return false;
                }
            }
            return true;
        } catch (Exception ex) {
            log.warn("Could not evaluate robots.txt for {}: {}", targetUrl, ex.getMessage());
            return true;
        }
    }

    public void enforceRateLimit(String targetUrl, int minIntervalMs) {
        try {
            String host = URI.create(targetUrl).getHost();
            if (host == null) return;
            long now = System.currentTimeMillis();
            Long prev = lastRequestAt.get(host);
            if (prev != null) {
                long wait = minIntervalMs - (now - prev);
                if (wait > 0) {
                    Thread.sleep(Math.min(wait, 5000));
                }
            }
            lastRequestAt.put(host, System.currentTimeMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
        }
    }

    private List<String> fetchDisallowedPaths(String baseUrl) {
        List<String> rules = new ArrayList<>();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/robots.txt"))
                    .timeout(Duration.ofSeconds(6))
                    .header("User-Agent", userAgent)
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300 && response.body() != null) {
                boolean applies = false;
                for (String rawLine : response.body().split("\\r?\\n")) {
                    String line = rawLine.split("#", 2)[0].trim();
                    if (line.isEmpty()) continue;
                    String lower = line.toLowerCase(Locale.ROOT);
                    if (lower.startsWith("user-agent:")) {
                        String agent = line.substring(11).trim().toLowerCase(Locale.ROOT);
                        applies = agent.equals("*") || agent.contains("scholarconnect");
                    } else if (applies && lower.startsWith("disallow:")) {
                        String path = line.substring(9).trim();
                        if (!path.isEmpty()) {
                            rules.add(path);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.debug("robots.txt unavailable for {}: {}", baseUrl, ex.getMessage());
        }
        return rules;
    }
}
