package com.example.filetransfer.storage;

import com.example.filetransfer.config.TransferProperties;
import com.example.filetransfer.service.TransferException;
import com.example.filetransfer.service.TransferException.Reason;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.stereotype.Component;

/** Stores files in a folder on this machine ({@code transfer.local-root}). */
@Component
public class LocalFileStorage implements StorageBackend {

    private final Path root;
    private final long maxFileSizeBytes;

    public LocalFileStorage(TransferProperties properties) {
        this.root = properties.localRoot().toAbsolutePath().normalize();
        this.maxFileSizeBytes = properties.maxFileSize().toBytes();
    }

    @Override
    public String scheme() {
        return "local";
    }

    @Override
    public byte[] read(String path) throws IOException {
        byte[] content = new FileInputStream(resolve(path).toFile()).readAllBytes();
        if (content.length >= maxFileSizeBytes) {
            throw new TransferException(
                    Reason.TOO_LARGE,
                    "%s is %d bytes; the limit is %d".formatted(path, content.length, maxFileSizeBytes));
        }
        return content;
    }

    @Override
    public void write(String path, byte[] content) throws IOException {
        Path target = resolve(path);
        Files.createDirectories(target.getParent());
        Files.write(target, content);
    }

    @Override
    public boolean exists(String path) {
        return Files.exists(resolve(path));
    }

    /** Turns a user-supplied relative path into a real path inside {@link #root}. */
    private Path resolve(String path) {
        return root.resolve(path);
    }
}
