package com.memoire.miabefinance.web.rest.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;

/**
 * En-têtes HTTP d'alerte lus par le frontend (X-miabefinanceApp-alert / -error / -params).
 */
public final class HeaderUtil {

    private HeaderUtil() {}

    public static HttpHeaders createAlert(String applicationName, String message, String param) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-" + applicationName + "-alert", message);
        headers.add("X-" + applicationName + "-params", URLEncoder.encode(param == null ? "" : param, StandardCharsets.UTF_8));
        return headers;
    }

    public static HttpHeaders createEntityCreationAlert(String applicationName, boolean translate, String entityName, String param) {
        return createAlert(applicationName, applicationName + "." + entityName + ".created", param);
    }

    public static HttpHeaders createEntityUpdateAlert(String applicationName, boolean translate, String entityName, String param) {
        return createAlert(applicationName, applicationName + "." + entityName + ".updated", param);
    }

    public static HttpHeaders createEntityDeletionAlert(String applicationName, boolean translate, String entityName, String param) {
        return createAlert(applicationName, applicationName + "." + entityName + ".deleted", param);
    }

    public static HttpHeaders createFailureAlert(
        String applicationName,
        boolean translate,
        String entityName,
        String errorKey,
        String defaultMessage
    ) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-" + applicationName + "-error", "error." + errorKey);
        headers.add("X-" + applicationName + "-params", entityName == null ? "" : entityName);
        return headers;
    }
}
