package ru.nzhiltsov.shortener;

import ru.nzhiltsov.shortener.cli.CommandHandler;
import ru.nzhiltsov.shortener.config.AppConfig;
import ru.nzhiltsov.shortener.repository.InMemoryShortLinkRepository;
import ru.nzhiltsov.shortener.service.ExpirationService;
import ru.nzhiltsov.shortener.service.ShortLinkService;

public class Main {

    public static void main(String[] args) {

        AppConfig config = new AppConfig();
        InMemoryShortLinkRepository repository =
                new InMemoryShortLinkRepository();

        new ExpirationService(
                repository,
                config.getExpirationCheckIntervalSeconds()
        );

        ShortLinkService shortLinkService =
                new ShortLinkService(repository, config);

        CommandHandler cli =
                new CommandHandler(shortLinkService, repository);

        System.out.println("🚀 URL Shortener started");
        cli.start();
    }
}
