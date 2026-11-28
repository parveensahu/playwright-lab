package com.learn.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Single source of truth for framework settings.
 *
 * Precedence (highest first):
 *   1. System property      mvn test -DbaseUrl=...
 *   2. Environment variable BASE_URL=...        (camelCase key -> UPPER_SNAKE_CASE)
 *   3. config.properties    on the classpath (src/main/resources)
 *   4. otherwise            IllegalArgumentException
 *
 * Secrets (tokens, API keys) must only ever come from 1 or 2, never from the file.
 */
public final class ConfigReader {

    private static final String FILE_NAME = "config.properties";
    private static final Properties PROPS = new Properties();

    // Runs once, the first time any ConfigReader method is called.
    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (in == null) {
                throw new IllegalStateException(
                        FILE_NAME + " not found on the classpath (expected in src/main/resources)");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + FILE_NAME, e);
        }
    }

    private ConfigReader() {
        // utility class: no instances
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvName(key));
        }
        if (isBlank(value)) {
            value = PROPS.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalArgumentException("Missing config key '" + key + "'. Set -D" + key
                    + ", env var " + toEnvName(key) + ", or add it to " + FILE_NAME);
        }
        return value.trim();
    }

    public static boolean getBoolean(String key) {
        String value = get(key).toLowerCase();
        if (value.equals("true")) {
            return true;
        }
        if (value.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException(
                "Config key '" + key + "' must be true or false, but was '" + value + "'");
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Config key '" + key + "' must be an integer, but was '" + value + "'", e);
        }
    }

    // "baseUrl" -> "BASE_URL", "defaultTimeoutMs" -> "DEFAULT_TIMEOUT_MS"
    private static String toEnvName(String key) {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
