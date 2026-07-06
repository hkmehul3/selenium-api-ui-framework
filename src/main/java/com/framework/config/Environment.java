package com.framework.config;

/**
 * Supported test environments. The active one is selected via the
 * "env" system property (see pom.xml Surefire config / Maven profiles),
 * defaulting to QA when nothing is specified.
 */
public enum Environment {
    DEV("config-dev.properties"),
    QA("config-qa.properties"),
    STAGING("config-staging.properties"),
    PROD("config-prod.properties");

    private final String fileName;

    Environment(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public static Environment fromSystemProperty() {
        String raw = System.getProperty("env", "qa").trim().toUpperCase();
        try {
            return Environment.valueOf(raw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown environment '" + raw + "'. Expected one of: dev, qa, staging, prod");
        }
    }
}
