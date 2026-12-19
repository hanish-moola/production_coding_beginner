package com.example.filetransfer.service;

import com.example.filetransfer.config.TransferProperties;
import com.example.filetransfer.domain.Transfer;
import com.example.filetransfer.domain.TransferRepository;
import com.example.filetransfer.service.TransferException.Reason;
import com.example.filetransfer.storage.Location;
import com.example.filetransfer.storage.StorageBackend;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Moves one file from a source location to a destination location and records the attempt. */
@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    private final Map<String, StorageBackend> backends;
    private final TransferRepository transfers;
    private final long maxFileSizeBytes;

    public TransferService(List<StorageBackend> backends, TransferRepository transfers, TransferProperties properties) {
        this.backends = backends.stream().collect(Collectors.toMap(StorageBackend::scheme, Function.identity()));
        this.transfers = transfers;
        this.maxFileSizeBytes = properties.maxFileSize().toBytes();
    }

    public Transfer transfer(String from, String to, boolean overwrite) {
        Location source = Location.parse(from);
        Location destination = Location.parse(to);
        StorageBackend sourceBackend = backendFor(source);
        StorageBackend destinationBackend = backendFor(destination);

        Transfer transfer = transfers.save(Transfer.start(from, to));
        try {
            byte[] content = sourceBackend.read(source.path());
            String checksum = sha256(content);
            transfer = transfers.save(transfer.succeeded(content.length, checksum));

            destinationBackend.write(destination.path(), content);

            log.info("Transferred {} -> {} ({} bytes)", from, to, content.length);
            return transfer;
        } catch (NoSuchFileException | FileNotFoundException e) {
            throw new TransferException(Reason.NOT_FOUND, "Not found: " + from, e);
        } catch (IOException e) {
            throw new TransferException(Reason.STORAGE_ERROR, "Transfer failed: " + e.getMessage(), e);
        }
    }

    private StorageBackend backendFor(Location location) {
        StorageBackend backend = backends.get(location.scheme());
        if (backend == null) {
            throw new TransferException(
                    Reason.INVALID_LOCATION,
                    "Unknown storage '%s'. Known: %s".formatted(location.scheme(), backends.keySet()));
        }
        return backend;
    }

    static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every JVM ships SHA-256", e);
        }
    }
}
