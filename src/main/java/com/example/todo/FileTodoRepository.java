package com.example.todo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * File-based repository storing todo items as newline-delimited records.
 * Each line is encoded as: id|descriptionBase64|dueDateIso|status|createdAtIso|updatedAtIso
 */
public class FileTodoRepository implements TodoRepository {
    private static final String FIELD_SEPARATOR = "|";
    private final Path storagePath;

    public FileTodoRepository(Path storagePath) {
        this.storagePath = storagePath;
    }

    @Override
    public List<TodoItem> findAll() {
        if (!Files.exists(storagePath)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
            List<TodoItem> items = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                items.add(deserialize(line));
            }
            items.sort(Comparator.comparing(TodoItem::getCreatedAt));
            return List.copyOf(items);
        } catch (IOException e) {
            throw new TodoStorageException("Failed to read todos from " + storagePath, e);
        }
    }

    @Override
    public Optional<TodoItem> findById(String id) {
        return findAll().stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    @Override
    public void saveAll(List<TodoItem> items) {
        try {
            Path parent = storagePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = items.stream()
                    .sorted(Comparator.comparing(TodoItem::getCreatedAt))
                    .map(this::serialize)
                    .collect(Collectors.toList());
            Path tempFile = Files.createTempFile(parent != null ? parent : storagePath.toAbsolutePath().getParent(), "todos", ".tmp");
            Files.write(tempFile, lines, StandardCharsets.UTF_8);
            Files.move(tempFile, storagePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new TodoStorageException("Failed to persist todos to " + storagePath, e);
        }
    }

    private String serialize(TodoItem item) {
        String dueDateStr = item.getDueDate() == null ? "" : item.getDueDate().toString();
        return String.join(FIELD_SEPARATOR,
                item.getId(),
                Base64.getEncoder().encodeToString(item.getDescription().getBytes(StandardCharsets.UTF_8)),
                dueDateStr,
                item.getStatus().name(),
                item.getCreatedAt().toString(),
                item.getUpdatedAt().toString());
    }

    private TodoItem deserialize(String line) {
        String[] parts = line.split(java.util.regex.Pattern.quote(FIELD_SEPARATOR), -1);
        if (parts.length != 6) {
            throw new TodoStorageException("Corrupted todo entry: " + line);
        }
        String id = parts[0];
        String description = new String(Base64.getDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        LocalDate dueDate = parts[2].isBlank() ? null : LocalDate.parse(parts[2]);
        TodoStatus status = TodoStatus.valueOf(parts[3]);
        OffsetDateTime createdAt = OffsetDateTime.parse(parts[4]);
        OffsetDateTime updatedAt = OffsetDateTime.parse(parts[5]);
        return new TodoItem(id, description, dueDate, status, createdAt, updatedAt);
    }
}
