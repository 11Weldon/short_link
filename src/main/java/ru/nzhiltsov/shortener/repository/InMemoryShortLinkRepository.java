package ru.nzhiltsov.shortener.repository;

import ru.nzhiltsov.shortener.domain.ShortLink;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryShortLinkRepository implements ShortLinkRepository {

    private final ConcurrentHashMap<String, ShortLink> storage = new ConcurrentHashMap<>();

    @Override
    public void save(ShortLink shortLink) {
        storage.put(shortLink.getShortCode(), shortLink);
    }

    @Override
    public Optional<ShortLink> findByCode(String shortCode) {
        return Optional.ofNullable(storage.get(shortCode));
    }

    @Override
    public List<ShortLink> findByOwner(UUID ownerId) {
        List<ShortLink> result = new ArrayList<>();
        for (ShortLink link : storage.values()) {
            if (link.getOwnerId().equals(ownerId)) {
                result.add(link);
            }
        }
        return result;
    }

    @Override
    public void delete(String shortCode) {
        storage.remove(shortCode);
    }

    @Override
    public List<ShortLink> findAll() {
        return new ArrayList<>(storage.values());
    }
}
