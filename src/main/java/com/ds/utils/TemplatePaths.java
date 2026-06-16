package com.ds.utils;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the directory used for sponsor application templates.
 *
 * The root path is configurable via {@code app.templates.dir} (env var:
 * APP_TEMPLATES_DIR). Defaults to ./templates relative to the JVM's working
 * directory, which works for both local dev and managed-PaaS deployments
 * (Render, Fly.io, etc.) where the working directory is writable.
 *
 * NOTE: on free PaaS tiers (Render, Fly.io free machines) the filesystem is
 * ephemeral — anything written here is lost on the next deploy or restart.
 * For persistent storage swap this implementation for an object-store
 * (S3 / GCS / Firebase Storage) — the API surface stays the same.
 */
@Component
public class TemplatePaths {

    private static final Logger log = LoggerFactory.getLogger(TemplatePaths.class);

    private final String configuredDir;

    public TemplatePaths(@Value("${app.templates.dir:./templates}") String configuredDir) {
        this.configuredDir = configuredDir;
    }

    @PostConstruct
    void init() {
        Path dir = Paths.get(configuredDir).toAbsolutePath();
        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
                log.info("Created templates directory: {}", dir);
            } else {
                log.info("Templates directory: {}", dir);
            }
        } catch (IOException e) {
            log.warn("Could not create templates directory {}: {}", dir, e.getMessage());
        }
    }

    /** Absolute directory under which sponsor templates live. */
    public Path dir() {
        return Paths.get(configuredDir).toAbsolutePath();
    }

    /** Resolve a single filename (e.g. "100001.docx") into a full path. */
    public Path resolve(String filename) {
        return dir().resolve(filename);
    }

    /**
     * Resolve a base path (without extension) for use with
     * {@link DocumentUtils#loadTemplate(String)}, which appends ".docx".
     */
    public String basePath(Long sponsorId) {
        return dir().resolve(String.valueOf(sponsorId)).toString();
    }
}
