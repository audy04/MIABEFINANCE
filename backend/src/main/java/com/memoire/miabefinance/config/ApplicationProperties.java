package com.memoire.miabefinance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.web.cors.CorsConfiguration;

/**
 * Propriétés de l'application (préfixe {@code application} dans application.yml).
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {

    /** Nom utilisé dans les en-têtes d'alerte HTTP (X-miabefinanceApp-alert). */
    private String clientAppName = "miabefinanceApp";

    private final Security security = new Security();
    private final Mail mail = new Mail();
    private final CorsConfiguration cors = new CorsConfiguration();
    private final Fedapay fedapay = new Fedapay();

    public String getClientAppName() {
        return clientAppName;
    }

    public void setClientAppName(String clientAppName) {
        this.clientAppName = clientAppName;
    }

    public Security getSecurity() {
        return security;
    }

    public Mail getMail() {
        return mail;
    }

    public CorsConfiguration getCors() {
        return cors;
    }

    public Fedapay getFedapay() {
        return fedapay;
    }

    public static class Security {

        private String contentSecurityPolicy = "default-src 'self'";
        private final Jwt jwt = new Jwt();

        public String getContentSecurityPolicy() {
            return contentSecurityPolicy;
        }

        public void setContentSecurityPolicy(String contentSecurityPolicy) {
            this.contentSecurityPolicy = contentSecurityPolicy;
        }

        public Jwt getJwt() {
            return jwt;
        }

        public static class Jwt {

            /** Secret HMAC encodé en base64 (au moins 512 bits). */
            private String base64Secret;
            private long tokenValidityInSeconds = 86400;
            private long tokenValidityInSecondsForRememberMe = 2592000;

            public String getBase64Secret() {
                return base64Secret;
            }

            public void setBase64Secret(String base64Secret) {
                this.base64Secret = base64Secret;
            }

            public long getTokenValidityInSeconds() {
                return tokenValidityInSeconds;
            }

            public void setTokenValidityInSeconds(long tokenValidityInSeconds) {
                this.tokenValidityInSeconds = tokenValidityInSeconds;
            }

            public long getTokenValidityInSecondsForRememberMe() {
                return tokenValidityInSecondsForRememberMe;
            }

            public void setTokenValidityInSecondsForRememberMe(long tokenValidityInSecondsForRememberMe) {
                this.tokenValidityInSecondsForRememberMe = tokenValidityInSecondsForRememberMe;
            }
        }
    }

    public static class Mail {

        private String from = "miabefinance@localhost";
        private String baseUrl = "http://localhost:8080";

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Fedapay {

        private String publicKey;
        private String privateKey;
        private String environment = "sandbox";
        private String callbackUrl;
        private String returnUrl;

        public String getPublicKey() {
            return publicKey;
        }

        public void setPublicKey(String publicKey) {
            this.publicKey = publicKey;
        }

        public String getPrivateKey() {
            return privateKey;
        }

        public void setPrivateKey(String privateKey) {
            this.privateKey = privateKey;
        }

        public String getEnvironment() {
            return environment;
        }

        public void setEnvironment(String environment) {
            this.environment = environment;
        }

        public String getCallbackUrl() {
            return callbackUrl;
        }

        public void setCallbackUrl(String callbackUrl) {
            this.callbackUrl = callbackUrl;
        }

        public String getReturnUrl() {
            return returnUrl;
        }

        public void setReturnUrl(String returnUrl) {
            this.returnUrl = returnUrl;
        }
    }
}
