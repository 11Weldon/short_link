package ru.nzhiltsov.shortener.service;

import ru.nzhiltsov.shortener.domain.ShortLink;
import ru.nzhiltsov.shortener.repository.ShortLinkRepository;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpirationService {

    private final ShortLinkRepository repository;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public ExpirationService(
            ShortLinkRepository repository,
            int checkIntervalSeconds
    ) {
        this.repository = repository;

        scheduler.scheduleAtFixedRate(
                this::removeExpiredLinks,
                checkIntervalSeconds,
                checkIntervalSeconds,
                TimeUnit.SECONDS
        );
    }

    private void removeExpiredLinks() {
        List<ShortLink> allLinks = repository.findAll();

        for (ShortLink link : allLinks) {
            if (link.isExpired()) {
                repository.delete(link.getShortCode());
                System.out.println(
                        "⏰ Link expired and removed: " + link.getShortCode()
                );
            }
        }
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
