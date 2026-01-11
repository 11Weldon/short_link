package ru.nzhiltsov.shortener.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {

    private final UUID id;
    private final List<String> shortLinks = new ArrayList<>();

    public User(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public List<String> getShortLinks() {
        return shortLinks;
    }

    public void addShortLink(String shortCode) {
        shortLinks.add(shortCode);
    }

    public void removeShortLink(String shortCode) {
        shortLinks.remove(shortCode);
    }
}
