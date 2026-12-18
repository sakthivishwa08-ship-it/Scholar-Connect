package com.scholarconnect.recommendation;

import com.scholarconnect.common.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/jpg", "image/png"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".jpg", ".jpeg", ".png");

    private final Path rootDir;

    public DocumentStorageService(@Value("${app.uploads.dir:./uploads/applications}") String uploadDir) {
        this.rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public StoredFileResult store(Long applicationId, String documentType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a non-empty file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 5 MB.");
        }

        String originalName = file.getOriginalFilename() == null ? "document" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        String ext = "";
        int dot = lowerName.lastIndexOf('.');
        if (dot >= 0) {
            ext = lowerName.substring(dot);
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Unsupported file extension. Only PDF, JPG, JPEG, and PNG files are allowed.");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!contentType.isBlank() && !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Unsupported file content type. Only PDF, JPG, JPEG, and PNG are allowed.");
        }

        try {
            Path appDir = rootDir.resolve("app-" + applicationId).normalize();
            if (!appDir.startsWith(rootDir)) {
                throw new IllegalArgumentException("Invalid storage path.");
            }
            Files.createDirectories(appDir);

            String safeDoc = documentType.replaceAll("[^A-Za-z0-9_\\-]", "_");
            String storedFilename = safeDoc + "_" + UUID.randomUUID() + ext;
            Path target = appDir.resolve(storedFilename).normalize();
            if (!target.startsWith(appDir)) {
                throw new IllegalArgumentException("Invalid target filename.");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            return new StoredFileResult(
                    originalName,
                    contentType.isBlank() ? inferContentType(ext) : contentType,
                    file.getSize(),
                    rootDir.relativize(target).toString().replace('\\', '/')
            );
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store uploaded file securely.", ex);
        }
    }

    public Resource loadAsResource(String storedPath) {
        try {
            Path file = rootDir.resolve(storedPath).normalize();
            if (!file.startsWith(rootDir) || !Files.exists(file)) {
                throw new ResourceNotFoundException("Uploaded document file not found.");
            }
            return new UrlResource(file.toUri());
        } catch (ResourceNotFoundException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResourceNotFoundException("Could not read uploaded document.");
        }
    }

    public void deleteIfExists(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) return;
        try {
            Path file = rootDir.resolve(storedPath).normalize();
            if (file.startsWith(rootDir)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
        }
    }

    private String inferContentType(String ext) {
        return switch (ext) {
            case ".pdf" -> "application/pdf";
            case ".png" -> "image/png";
            default -> "image/jpeg";
        };
    }

    public record StoredFileResult(String originalFilename, String contentType, long fileSize, String storedPath) {}
}
