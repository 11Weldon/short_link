package ru.nzhiltsov.shortener.repository;

import ru.nzhiltsov.shortener.domain.ShortLink;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShortLinkRepository {

    void save(ShortLink shortLink);

    Optional<ShortLink> findByCode(String shortCode);

    List<ShortLink> findByOwner(UUID ownerId);

    void delete(String shortCode);

    List<ShortLink> findAll();
}
