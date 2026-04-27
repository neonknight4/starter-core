package com.itsinbox.starter.web;

import com.itsinbox.starter.service.AppLanguageService;
import com.itsinbox.starter.util.LocaleUtil;
import com.itsinbox.starter.util.ResourceBundleMap;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

public class LocaleFilter implements Filter {

    private final AppLanguageService appLanguageService = new AppLanguageService();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        Map<String, String> supportedLanguages = loadSupportedLanguages();
        httpRequest.setAttribute(LocaleUtil.SUPPORTED_LANGUAGES_ATTRIBUTE, supportedLanguages);

        String language = httpRequest.getParameter("lang");
        if (supportedLanguages.containsKey(language)) {
            LocaleUtil.storeLocale(httpRequest, language);
        }

        Locale locale = LocaleUtil.resolveLocale(httpRequest);
        ResourceBundle bundle = ResourceBundle.getBundle(LocaleUtil.BUNDLE_NAME, locale);
        httpRequest.setAttribute("i18n", new ResourceBundleMap(bundle));
        httpRequest.setAttribute("lang", LocaleUtil.getLanguageTag(locale));

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private Map<String, String> loadSupportedLanguages() {
        try {
            Map<String, String> languages = appLanguageService.findActiveLanguageOptions();
            if (!languages.isEmpty()) {
                return languages;
            }
        } catch (SQLException ignored) {
        }
        return LocaleUtil.getDefaultSupportedLanguages();
    }
}
