package com.example.filetransfer.storage;

import com.example.filetransfer.service.TransferException;
import com.example.filetransfer.service.TransferException.Reason;

/** A parsed location string such as {@code local:inbox/a.txt} or {@code db:a.txt}. */
public record Location(String scheme, String path) {

    public static Location parse(String raw) {
        int colon = raw == null ? -1 : raw.indexOf(':');
        if (colon <= 0 || colon == raw.length() - 1) {
            throw new TransferException(
                    Reason.INVALID_LOCATION, "Location must look like 'local:<path>' or 'db:<name>', got: " + raw);
        }
        return new Location(raw.substring(0, colon), raw.substring(colon + 1));
    }

    @Override
    public String toString() {
        return scheme + ":" + path;
    }
}
