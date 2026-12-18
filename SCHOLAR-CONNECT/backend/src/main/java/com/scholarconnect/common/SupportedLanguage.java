package com.scholarconnect.common;

import java.util.List;
import java.util.Locale;

public final class SupportedLanguage {
    public static final String DEFAULT = "en";
    public static final List<String> ALL = List.of("en", "ta", "hi", "te", "ml", "kn");

    private SupportedLanguage() {}

    public static String normalize(String code) {
        if (code == null || code.isBlank()) {
            return DEFAULT;
        }
        String lower = code.trim().toLowerCase(Locale.ROOT);
        int dash = lower.indexOf('-');
        if (dash > 0) {
            lower = lower.substring(0, dash);
        }
        return ALL.contains(lower) ? lower : DEFAULT;
    }

    public static boolean isSupported(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        return ALL.contains(code.trim().toLowerCase(Locale.ROOT));
    }
}
