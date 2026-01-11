package ru.nzhiltsov.shortener.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private final Properties properties = new Properties();

    public AppConfig() {
        try (InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (is == null) {
                throw new RuntimeException(
                        "application.properties not found in classpath"
                );
            }

            properties.load(is);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }

    public int getTtlHours() {
        return Integer.parseInt(properties.getProperty("app.ttl.hours"));
    }

    public int getDefaultMaxClicks() {
        return Integer.parseInt(
                properties.getProperty("app.default.maxClicks")
        );
    }

    public int getShortLinkLength() {
        return Integer.parseInt(
                properties.getProperty("app.shortlink.length")
        );
    }

    public int getExpirationCheckIntervalSeconds() {
        return Integer.parseInt(
                properties.getProperty("app.expiration.check.interval.seconds")
        );
    }
}
