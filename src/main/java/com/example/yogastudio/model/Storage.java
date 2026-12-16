package com.example.yogastudio.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Единое место чтения и записи файлов с данными.
 * При запуске из корня проекта используется src/main/resources/Files,
 * иначе — папка data, в которую при первом обращении копируются начальные данные.
 */
final class Storage {

    private Storage() {
    }

    private static Path file(String name) throws IOException {
        Path project = Path.of("src", "main", "resources", "Files");
        Path dir = Files.isDirectory(project) ? project : Path.of("data");
        Files.createDirectories(dir);
        Path file = dir.resolve(name);
        if (Files.notExists(file)) {
            try (InputStream in = Storage.class.getResourceAsStream("/Files/" + name)) {
                if (in != null) {
                    Files.copy(in, file);
                } else {
                    Files.createFile(file);
                }
            }
        }
        return file;
    }

    /** Все непустые строки файла. */
    static List<String> readLines(String name) {
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(file(name), StandardCharsets.UTF_8));
            lines.removeIf(String::isBlank);
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать файл " + name, e);
        }
    }

    /** Перезаписывает файл целиком (через временный файл, чтобы не потерять данные при сбое). */
    static void writeLines(String name, List<String> lines) {
        try {
            Path target = file(name);
            Path temp = target.resolveSibling(name + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось записать файл " + name, e);
        }
    }

    static void appendLine(String name, String line) {
        List<String> lines = readLines(name);
        lines.add(line);
        writeLines(name, lines);
    }
}
