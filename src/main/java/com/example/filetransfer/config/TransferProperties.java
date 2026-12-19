package com.example.filetransfer.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

/**
 * Settings under {@code transfer.*} in application.yml.
 *
 * @param localRoot   folder that {@code local:} locations are resolved against
 * @param maxFileSize largest file we agree to move
 */
@ConfigurationProperties("transfer")
public record TransferProperties(Path localRoot, DataSize maxFileSize) {}
