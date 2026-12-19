package com.example.filetransfer.domain;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** One row of the {@code transfers} audit table: every attempt is recorded, successful or not. */
@Table("transfers")
public record Transfer(
        @Id Long id,
        String source,
        String destination,
        TransferStatus status,
        Long sizeBytes,
        String sha256,
        String error,
        Instant createdAt,
        Instant updatedAt) {

    public static Transfer start(String source, String destination) {
        Instant now = Instant.now();
        return new Transfer(null, source, destination, TransferStatus.IN_PROGRESS, null, null, null, now, now);
    }

    public Transfer succeeded(long sizeBytes, String sha256) {
        return new Transfer(
                id, source, destination, TransferStatus.SUCCEEDED, sizeBytes, sha256, null, createdAt, Instant.now());
    }

    public Transfer failed(String error) {
        return new Transfer(
                id, source, destination, TransferStatus.FAILED, sizeBytes, sha256, error, createdAt, Instant.now());
    }
}
