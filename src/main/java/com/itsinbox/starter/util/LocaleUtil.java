package com.itsinbox.starter.util;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.text.MessageFormat;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class LocaleUtil {

    public static final String BUNDLE_NAME = "i18n.messages";
    public static final String DEFAULT_LANGUAGE = "sr";
    public static final String SUPPORTED_LANGUAGES_ATTRIBUTE = "supportedLanguages";

    private static final Map<String, Locale> SUPPORTED_LOCALES = createSupportedLocales();

    private LocaleUtil() {
    }

    public static Locale resolveLocale(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object sessionLocale = session.getAttribute(SessionKeys.LOCALE);
            if (sessionLocale instanceof String languageCode) {
                return resolveLocale(languageCode);
            }
        }

        Locale requestLocale = request.getLocale();
        if (requestLocale != null) {
            String language = requestLocale.getLanguage();
            if (SUPPORTED_LOCALES.containsKey(language)) {
                return SUPPORTED_LOCALES.get(language);
            }
        }

        return SUPPORTED_LOCALES.get(DEFAULT_LANGUAGE);
    }

    public static Locale resolveLocale(String languageCode) {
        if (languageCode == null) {
            return SUPPORTED_LOCALES.get(DEFAULT_LANGUAGE);
        }
        Locale locale = SUPPORTED_LOCALES.get(languageCode.trim().toLowerCase(Locale.ROOT));
        return locale != null ? locale : SUPPORTED_LOCALES.get(DEFAULT_LANGUAGE);
    }

    public static void storeLocale(HttpServletRequest request, String languageCode) {
        String normalizedLanguage = normalizeLanguage(languageCode);
        request.getSession(true).setAttribute(SessionKeys.LOCALE, normalizedLanguage);
    }

    public static boolean isSupportedLanguage(String languageCode) {
        return SUPPORTED_LOCALES.containsKey(normalizeLanguage(languageCode));
    }

    public static String getLanguageTag(HttpServletRequest request) {
        return resolveLocale(request).getLanguage();
    }

    public static String getLanguageTag(Locale locale) {
        return locale == null ? DEFAULT_LANGUAGE : locale.getLanguage();
    }

    public static String message(HttpServletRequest request, String key) {
        return message(resolveLocale(request), key);
    }

    public static String format(HttpServletRequest request, String key, Object... args) {
        return format(resolveLocale(request), key, args);
    }

    public static String message(Locale locale, String key) {
        try {
            return ResourceBundle.getBundle(BUNDLE_NAME, locale).getString(key);
        } catch (MissingResourceException ex) {
            return "??" + key + "??";
        }
    }

    public static String format(Locale locale, String key, Object... args) {
        return MessageFormat.format(message(locale, key), args);
    }

    public static Map<String, String> getSupportedLanguages(HttpServletRequest request) {
        Object languages = request.getAttribute(SUPPORTED_LANGUAGES_ATTRIBUTE);
        if (languages instanceof Map<?, ?> typedMap) {
            Map<String, String> normalized = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : typedMap.entrySet()) {
                if (entry.getKey() instanceof String key && entry.getValue() instanceof String value) {
                    normalized.put(key, value);
                }
            }
            if (!normalized.isEmpty()) {
                return normalized;
            }
        }
        return getDefaultSupportedLanguages();
    }

    public static Map<String, String> getDefaultSupportedLanguages() {
        Map<String, String> languages = new LinkedHashMap<>();
        languages.put("sr", "Srpski");
        languages.put("en", "English");
        return languages;
    }

    public static String appendLanguage(String path, HttpServletRequest request) {
        String separator = path.contains("?") ? "&" : "?";
        return path + separator + "lang=" + getLanguageTag(request);
    }

    private static String normalizeLanguage(String languageCode) {
        if (languageCode == null) {
            return DEFAULT_LANGUAGE;
        }
        return languageCode.trim().toLowerCase(Locale.ROOT);
    }

    private static Map<String, Locale> createSupportedLocales() {
        Map<String, Locale> locales = new LinkedHashMap<>();
        locales.put("sr", Locale.forLanguageTag("sr"));
        locales.put("en", Locale.ENGLISH);
        return Map.copyOf(locales);
    }
}
