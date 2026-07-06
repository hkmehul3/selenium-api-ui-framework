package com.framework.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads the properties file for the active {@link Environment} once per JVM
 * and exposes typed getters. Centralizing config here means every layer
 * (UI pages, API client, tests) reads settings the same way instead of
 * hardcoding values, and secrets never need to be committed to the repo.
 *
 * <p>Values of the form {@code ${ENV_VAR_NAME}} are resolved against
 * environment variables at load time, so CI can inject credentials
 * (e.g. STAGING_UI_PASSWORD) without them ever touching the properties file.
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Pattern ENV_VAR_PATTERN = Pattern.compile("\\$\\{([A-Z0-9_]+)}");
    private static final Properties PROPERTIES = new Properties();
    private static final Environment ACTIVE_ENVIRONMENT;

    static {
        ACTIVE_ENVIRONMENT = Environment.fromSystemProperty();
        String fileName = ACTIVE_ENVIRONMENT.getFileName();

        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new RuntimeException(fileName + " not found on classpath");
            }
            PROPERTIES.load(input);
            log.info("Loaded configuration for environment: {}", ACTIVE_ENVIRONMENT);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + fileName, e);
        }
    }

    private ConfigReader() {
    }

    public static Environment getActiveEnvironment() {
        return ACTIVE_ENVIRONMENT;
    }

    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Missing config key: " + key);
        }
        return resolveEnvVars(value.trim());
    }

    public static String get(String key, String defaultValue) {
        String value = PROPERTIES.getProperty(key, defaultValue);
        return resolveEnvVars(value.trim());
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /**
     * Replaces any {@code ${VAR_NAME}} placeholder with the corresponding
     * environment variable. If the variable isn't set, the placeholder is
     * left as-is and a warning is logged rather than silently proceeding
     * with a blank credential.
     */
    private static String resolveEnvVars(String rawValue) {
        Matcher matcher = ENV_VAR_PATTERN.matcher(rawValue);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String varName = matcher.group(1);
            String varValue = System.getenv(varName);
            if (varValue == null) {
                log.warn("Environment variable '{}' referenced in config is not set", varName);
                varValue = matcher.group(0);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(varValue));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
