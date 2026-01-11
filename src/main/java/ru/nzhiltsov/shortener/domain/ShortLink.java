package ru.nzhiltsov.shortener.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class ShortLink {

    private final String shortCode;
    private final String originalUrl;
    private final UUID ownerId;

    private int maxClicks;
    private int clicks;

    private final Instant createdAt;
    private final Duration ttl;

    public ShortLink(
            String shortCode,
            String originalUrl,
            UUID ownerId,
            int maxClicks,
            Duration ttl
    ) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.maxClicks = maxClicks;
        this.ttl = ttl;
        this.createdAt = Instant.now();
        this.clicks = 0;
    }

    /* ===== Business logic ===== */

    public boolean isExpired() {
        return Instant.now().isAfter(createdAt.plus(ttl));
    }

    public void incrementClicks() {
        this.clicks++;
    }

    public void setMaxClicks(int maxClicks) {
        this.maxClicks = maxClicks;
    }

    /* ===== Getters ===== */

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public int getClicks() {
        return clicks;
    }
}
