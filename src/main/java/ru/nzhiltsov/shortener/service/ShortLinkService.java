package ru.nzhiltsov.shortener.service;

import ru.nzhiltsov.shortener.config.AppConfig;
import ru.nzhiltsov.shortener.domain.ShortLink;
import ru.nzhiltsov.shortener.repository.ShortLinkRepository;
import ru.nzhiltsov.shortener.util.HashGenerator;
import ru.nzhiltsov.shortener.util.UrlValidatorUtil;

import java.awt.Desktop;
import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public class ShortLinkService {

    private final ShortLinkRepository repository;
    private final AppConfig config;

    public ShortLinkService(ShortLinkRepository repository, AppConfig config) {
        this.repository = repository;
        this.config = config;
    }

    public ShortLink create(
            String originalUrl,
            UUID userId,
            Integer maxClicks
    ) {
        if (!UrlValidatorUtil.isValid(originalUrl)) {
            throw new IllegalArgumentException("Invalid URL");
        }

        int clicksLimit = maxClicks != null
                ? maxClicks
                : config.getDefaultMaxClicks();

        String shortCode = HashGenerator.generate(
                originalUrl,
                userId,
                config.getShortLinkLength()
        );

        ShortLink link = new ShortLink(
                shortCode,
                originalUrl,
                userId,
                clicksLimit,
                Duration.ofHours(config.getTtlHours())
        );

        repository.save(link);
        return link;
    }

    public String open(String shortCode) {
        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Short link not found")
                );

        if (link.isExpired()) {
            repository.delete(shortCode);
            throw new IllegalStateException("Link expired");
        }

        if (link.getClicks() >= link.getMaxClicks()) {
            throw new IllegalStateException("Click limit exceeded");
        }

        link.incrementClicks();

        System.out.println("➡ Redirecting to " + link.getOriginalUrl());
        return link.getOriginalUrl();
    }


    public void delete(String shortCode, UUID userId) {
        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Link not found"));

        if (!link.getOwnerId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        repository.delete(shortCode);
        System.out.println("🗑 Link deleted");
    }

    public void updateLimit(
            String shortCode,
            UUID userId,
            int newLimit
    ) {
        if (newLimit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Link not found"));

        if (!link.getOwnerId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        if (newLimit <= link.getClicks()) {
            throw new IllegalArgumentException(
                    "New limit must be greater than current clicks"
            );
        }

        link.setMaxClicks(newLimit);

        System.out.println(
                "✔ Limit updated to " + newLimit
        );
    }

}
