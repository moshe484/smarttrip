
package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.dto.request.CreateEventDocumentRequest;
import com.smarttrip.smarttrip.dto.response.EventDocumentResponse;
import com.smarttrip.smarttrip.enums.Role;
import com.smarttrip.smarttrip.exception.BusinessException;
import com.smarttrip.smarttrip.exception.ResourceNotFoundException;
import com.smarttrip.smarttrip.repository.EventDocumentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.StandardOpenOption;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class DocumentFileService {

    private static final int MAX_FILE_SIZE =
            20 * 1024 * 1024;

    private static final System.Logger LOGGER =
            System.getLogger(
                    DocumentFileService.class.getName()
            );

    private final SchoolAccessService access;
    private final EventDocumentService documents;
    private final EventDocumentRepository repo;
    private final Path root;

    public DocumentFileService(
            SchoolAccessService access,
            EventDocumentService documents,
            EventDocumentRepository repo,
            @Value("${smarttrip.storage.root:${user.home}/.smarttrip/documents}")
            String root) {

        this.access = access;
        this.documents = documents;
        this.repo = repo;

        this.root = Path.of(root)
                .toAbsolutePath()
                .normalize();
    }

    // ==========================================
    // Upload Document
    // ==========================================

    @Transactional
    public EventDocumentResponse upload(
            Long schoolId,
            Long eventId,
            CreateEventDocumentRequest request,
            MultipartFile file) {

        access.write(
                schoolId,
                Role.SCHOOL_ADMIN,
                Role.PRINCIPAL,
                Role.SECRETARY,
                Role.TRIP_COORDINATOR,
                Role.SOCIAL_COORDINATOR
        );

        access.validate(request);

        access.check(
                file != null
                        && !file.isEmpty()
                        && file.getSize() <= MAX_FILE_SIZE,
                "גודל קובץ לא תקין"
        );

        String name = file.getOriginalFilename();

        validateFileName(name);

        String key = schoolId + "/" + UUID.randomUUID();

        Path target = root.resolve(key).normalize();

        access.check(
                target.startsWith(root),
                "נתיב אחסון לא תקין"
        );

        try {

            byte[] bytes;

            try (InputStream in = file.getInputStream()) {
                bytes = in.readNBytes(MAX_FILE_SIZE + 1);
            }

            access.check(
                    bytes.length > 0
                            && bytes.length <= MAX_FILE_SIZE,
                    "גודל קובץ לא תקין"
            );

            String type = detect(bytes);

            validateExtension(name, type);

            Files.createDirectories(root);

            Path folder = target.getParent();

            Files.createDirectories(folder);

            if (Files.isSymbolicLink(folder)
                    || !folder.toRealPath().equals(
                    root.toRealPath()
                            .resolve(schoolId.toString())
            )) {

                throw new IOException(
                        "Invalid storage directory"
                );
            }

            boolean created = false;

            try {

                try (OutputStream out =
                             Files.newOutputStream(
                                     target,
                                     StandardOpenOption.CREATE_NEW,
                                     StandardOpenOption.WRITE
                             )) {

                    created = true;
                    out.write(bytes);
                }

                registerRollbackCleanup(target);

            } catch (IOException | RuntimeException ex) {

                if (created) {
                    try {
                        Files.deleteIfExists(target);
                    } catch (IOException cleanup) {
                        ex.addSuppressed(cleanup);
                    }
                }

                throw ex;
            }

            return documents.registerStoredDocument(
                    schoolId,
                    eventId,
                    request,
                    name,
                    key,
                    type,
                    (long) bytes.length
            );

        } catch (IOException ex) {

            throw new UncheckedIOException(
                    "Document storage failed",
                    ex
            );
        }
    }

    // ==========================================
    // File Name Validation
    // ==========================================

    private void validateFileName(String name) {

        access.check(
                name != null
                        && !name.isBlank()
                        && name.length() <= 255
                        && !name.contains("/")
                        && !name.contains("\\")
                        && name.chars()
                        .noneMatch(Character::isISOControl),
                "שם קובץ לא תקין"
        );
    }

    // ==========================================
    // File Extension Validation
    // ==========================================

    private void validateExtension(
            String name,
            String type) {

        String lower = name.toLowerCase(Locale.ROOT);

        boolean valid = switch (type) {

            case "application/pdf" ->
                    lower.endsWith(".pdf");

            case "image/jpeg" ->
                    lower.endsWith(".jpg")
                            || lower.endsWith(".jpeg");

            case "image/png" ->
                    lower.endsWith(".png");

            default -> false;
        };

        access.check(
                valid,
                "סיומת הקובץ אינה תואמת לתוכן"
        );
    }

    // ==========================================
    // File Content Detection
    // ==========================================

    private String detect(byte[] bytes) {

        // PDF

        if (bytes.length >= 5
                && bytes[0] == 37
                && bytes[1] == 80
                && bytes[2] == 68
                && bytes[3] == 70
                && bytes[4] == 45) {

            return "application/pdf";
        }

        // JPEG

        if (bytes.length >= 3
                && (bytes[0] & 255) == 255
                && (bytes[1] & 255) == 216
                && (bytes[2] & 255) == 255) {

            return "image/jpeg";
        }

        // PNG

        if (bytes.length >= 8
                && (bytes[0] & 255) == 137
                && bytes[1] == 80
                && bytes[2] == 78
                && bytes[3] == 71
                && bytes[4] == 13
                && bytes[5] == 10
                && bytes[6] == 26
                && bytes[7] == 10) {

            return "image/png";
        }

        throw new BusinessException(
                "ניתן להעלות PDF, JPG או PNG בלבד"
        );
    }

    // ==========================================
    // Transaction Rollback Cleanup
    // ==========================================

    private void registerRollbackCleanup(Path target) {

        TransactionSynchronizationManager
                .registerSynchronization(
                        new TransactionSynchronization() {

                            @Override
                            public void afterCompletion(int status) {

                                if (status ==
                                        TransactionSynchronization
                                                .STATUS_ROLLED_BACK) {

                                    try {

                                        Files.deleteIfExists(target);

                                    } catch (IOException ex) {

                                        LOGGER.log(
                                                System.Logger.Level.ERROR,
                                                "Document rollback cleanup failed",
                                                ex
                                        );
                                    }

                                } else if (status ==
                                        TransactionSynchronization
                                                .STATUS_UNKNOWN) {

                                    LOGGER.log(
                                            System.Logger.Level.WARNING,
                                            "Document transaction outcome unknown"
                                    );
                                }
                            }
                        }
                );
    }

    // ==========================================
    // Download Response
    // ==========================================

    public record Download(
            String name,
            byte[] bytes
    ) {
    }

    // ==========================================
    // Download Document
    // ==========================================

    @Transactional(readOnly = true)
    public Download download(
            Long schoolId,
            Long id) {

        access.read(schoolId);

        var doc = access.require(
                repo.findByIdAndSchool_Id(id, schoolId)
        );

        String key = doc.getStorageKey();

        if (key == null
                || !key.matches(
                schoolId
                        + "/[0-9a-f]{8}-[0-9a-f]{4}"
                        + "-[0-9a-f]{4}-[0-9a-f]{4}"
                        + "-[0-9a-f]{12}"
        )) {

            throw new ResourceNotFoundException(
                    "קובץ לא נמצא"
            );
        }

        Path path = root.resolve(key).normalize();

        try {

            if (!path.startsWith(root)
                    || !Files.isRegularFile(
                    path,
                    LinkOption.NOFOLLOW_LINKS
            )
                    || !path.toRealPath().startsWith(
                    root.toRealPath()
            )
                    || Files.size(path) > MAX_FILE_SIZE) {

                throw new ResourceNotFoundException(
                        "קובץ לא נמצא"
                );
            }

            Path folder = path.getParent();

            if (Files.isSymbolicLink(folder)
                    || !folder.toRealPath().equals(
                    root.toRealPath()
                            .resolve(schoolId.toString())
            )) {

                throw new ResourceNotFoundException(
                        "קובץ לא נמצא"
                );
            }

            try (InputStream in =
                         Files.newInputStream(
                                 path,
                                 LinkOption.NOFOLLOW_LINKS
                         )) {

                byte[] bytes =
                        in.readNBytes(MAX_FILE_SIZE + 1);

                if (bytes.length == 0
                        || bytes.length > MAX_FILE_SIZE
                        || !Objects.equals(
                        doc.getFileSize(),
                        (long) bytes.length
                )) {

                    throw new ResourceNotFoundException(
                            "קובץ לא נמצא"
                    );
                }

                return new Download(
                        doc.getOriginalFileName(),
                        bytes
                );
            }

        } catch (IOException ex) {

            throw new ResourceNotFoundException(
                    "קובץ לא נמצא"
            );
        }
    }
}
