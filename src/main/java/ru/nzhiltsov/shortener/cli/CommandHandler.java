package ru.nzhiltsov.shortener.cli;

import ru.nzhiltsov.shortener.domain.ShortLink;
import ru.nzhiltsov.shortener.repository.ShortLinkRepository;
import ru.nzhiltsov.shortener.service.ShortLinkService;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class CommandHandler {

    private final ShortLinkService shortLinkService;
    private final ShortLinkRepository repository;
    private UUID currentUserId;

    public CommandHandler(
            ShortLinkService shortLinkService,
            ShortLinkRepository repository
    ) {
        this.shortLinkService = shortLinkService;
        this.repository = repository;
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("🧑 New user will be created on first link creation");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();

            if (input.isBlank()) continue;

            String[] parts = input.split("\\s+");

            try {
                switch (parts[0]) {
                    case "create" -> create(parts);
                    case "open" -> open(parts);
                    case "list" -> list();
                    case "delete" -> delete(parts);
                    case "edit" -> edit(parts);
                    case "help" -> help();
                    case "exit" -> {
                        System.out.println("👋 Bye!");
                        return;
                    }
                    default -> System.out.println("❓ Unknown command. Type 'help'");
                }
            } catch (Exception e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
    }

    private void create(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: create <url> [maxClicks]");
            return;
        }

        if (currentUserId == null) {
            currentUserId = UUID.randomUUID();
            System.out.println("🆔 Your user UUID: " + currentUserId);
        }

        Integer maxClicks = parts.length >= 3
                ? Integer.parseInt(parts[2])
                : null;

        ShortLink link = shortLinkService.create(
                parts[1],
                currentUserId,
                maxClicks
        );

        System.out.println("✔ Short link created");
        System.out.println("Short code: " + link.getShortCode());
    }

    private void open(String[] parts) {
        if (parts.length != 2) {
            System.out.println("Usage: open <shortCode>");
            return;
        }

        shortLinkService.open(parts[1]);
    }

    private void list() {
        if (currentUserId == null) {
            System.out.println("No links yet");
            return;
        }

        List<ShortLink> links = repository.findByOwner(currentUserId);

        if (links.isEmpty()) {
            System.out.println("No links found");
            return;
        }

        for (ShortLink link : links) {
            System.out.println(
                    link.getShortCode() +
                            " | clicks: " + link.getClicks() +
                            "/" + link.getMaxClicks()
            );
        }
    }

    private void delete(String[] parts) {
        if (parts.length != 2) {
            System.out.println("Usage: delete <shortCode>");
            return;
        }

        shortLinkService.delete(parts[1], currentUserId);
    }

    private void edit(String[] parts) {
        if (parts.length != 3) {
            System.out.println("Usage: edit <shortCode> <newLimit>");
            return;
        }

        String code = parts[1];
        int newLimit = Integer.parseInt(parts[2]);

        ShortLink link = repository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Link not found"));

        if (!link.getOwnerId().equals(currentUserId)) {
            throw new SecurityException("Access denied");
        }

        shortLinkService.updateLimit(code, currentUserId, newLimit);
    }

    private void help() {
        System.out.println("""
                Available commands:
                create <url> [maxClicks]
                open <shortCode>
                list
                delete <shortCode>
                edit <shortCode> <newLimit>
                help
                exit
                """);
    }
}
