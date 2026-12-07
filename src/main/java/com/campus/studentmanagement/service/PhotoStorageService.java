package com.campus.studentmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Saves student photos to disk and returns the generated file name. */
@Service
public class PhotoStorageService {

    private static final long MAX_BYTES = 2 * 1024 * 1024; // 2 MB
    private static final Map<String, String> TYPES = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final Path root;

    public PhotoStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("students");
        Files.createDirectories(root);
    }

    public Path getRoot() { return root; }

    /** Returns an error message if the file is not acceptable, otherwise null. */
    public String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        if (file.getSize() > MAX_BYTES) return "Photo must be 2 MB or smaller";
        if (!TYPES.containsKey(file.getContentType())) return "Photo must be a JPG, PNG or WEBP image";
        return null;
    }

    public String save(MultipartFile file) throws IOException {
        String name = UUID.randomUUID() + TYPES.get(file.getContentType());
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        }
        return name;
    }

    public void delete(String name) {
        if (name == null || name.isBlank()) return;
        try {
            Files.deleteIfExists(root.resolve(Paths.get(name).getFileName().toString()));
        } catch (IOException ignored) { }
    }
}
