package com.example.filetransfer.api;

import com.example.filetransfer.domain.Transfer;
import com.example.filetransfer.domain.TransferStatus;
import java.time.Instant;

/** What the API returns. Kept separate from {@link Transfer} so the database shape can change without breaking clients. */
public record TransferResponse(
        long id,
        String from,
        String to,
        TransferStatus status,
        Long sizeBytes,
        String sha256,
        String error,
        Instant createdAt) {

    static TransferResponse from(Transfer t) {
        return new TransferResponse(
                t.id(), t.source(), t.destination(), t.status(), t.sizeBytes(), t.sha256(), t.error(), t.createdAt());
    }
}
