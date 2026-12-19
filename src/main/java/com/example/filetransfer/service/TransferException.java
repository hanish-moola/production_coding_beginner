package com.example.filetransfer.service;

/** Any expected way a transfer can fail. {@link Reason} tells callers (REST, CLI) how to report it. */
public class TransferException extends RuntimeException {

    public enum Reason {
        INVALID_LOCATION,
        NOT_FOUND,
        ALREADY_EXISTS,
        TOO_LARGE,
        CHECKSUM_MISMATCH,
        STORAGE_ERROR
    }

    private final Reason reason;

    public TransferException(Reason reason, String message) {
        this(reason, message, null);
    }

    public TransferException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
