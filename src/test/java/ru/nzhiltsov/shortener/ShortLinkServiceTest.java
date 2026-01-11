package ru.nzhiltsov.shortener;

import org.junit.jupiter.api.Test;
import ru.nzhiltsov.shortener.config.AppConfig;
import ru.nzhiltsov.shortener.repository.InMemoryShortLinkRepository;
import ru.nzhiltsov.shortener.service.ShortLinkService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class ShortLinkServiceTest {

    @Test
    void sameUrlDifferentUsers_haveDifferentShortCodes() {
        AppConfig config = new AppConfig();
        InMemoryShortLinkRepository repo = new InMemoryShortLinkRepository();
        ShortLinkService service = new ShortLinkService(repo, config);

        String url = "https://example.com";

        var link1 = service.create(url, UUID.randomUUID(), 5);
        var link2 = service.create(url, UUID.randomUUID(), 5);

        assertNotEquals(
                link1.getShortCode(),
                link2.getShortCode()
        );
    }

    @Test
    void linkBlockedAfterMaxClicks() {
        AppConfig config = new AppConfig();
        InMemoryShortLinkRepository repo = new InMemoryShortLinkRepository();
        ShortLinkService service = new ShortLinkService(repo, config);

        var user = UUID.randomUUID();
        var link = service.create(
                "https://example.com",
                user,
                2
        );

        service.open(link.getShortCode());
        service.open(link.getShortCode());

        Exception ex = assertThrows(
                IllegalStateException.class,
                () -> service.open(link.getShortCode())
        );

        assertTrue(ex.getMessage().contains("limit"));
    }

    @Test
    void expiredLinkCannotBeOpened() {
        AppConfig config = new AppConfig() {
            @Override
            public int getTtlHours() {
                return 0; // мгновенно протухает
            }
        };

        InMemoryShortLinkRepository repo = new InMemoryShortLinkRepository();
        ShortLinkService service = new ShortLinkService(repo, config);

        var link = service.create(
                "https://example.com",
                UUID.randomUUID(),
                5
        );

        Exception ex = assertThrows(
                IllegalStateException.class,
                () -> service.open(link.getShortCode())
        );

        assertTrue(ex.getMessage().contains("expired"));
    }

    @Test
    void onlyOwnerCanEditLimit() {
        AppConfig config = new AppConfig();
        InMemoryShortLinkRepository repo = new InMemoryShortLinkRepository();
        ShortLinkService service = new ShortLinkService(repo, config);

        UUID owner = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();

        var link = service.create(
                "https://example.com",
                owner,
                5
        );

        assertThrows(
                SecurityException.class,
                () -> service.updateLimit(
                        link.getShortCode(),
                        stranger,
                        10
                )
        );
    }

    @Test
    void ownerCanIncreaseLimit() {
        AppConfig config = new AppConfig();
        InMemoryShortLinkRepository repo = new InMemoryShortLinkRepository();
        ShortLinkService service = new ShortLinkService(repo, config);

        UUID owner = UUID.randomUUID();
        var link = service.create(
                "https://example.com",
                owner,
                2
        );

        service.open(link.getShortCode());

        service.updateLimit(
                link.getShortCode(),
                owner,
                5
        );

        assertEquals(5, link.getMaxClicks());
    }


}
