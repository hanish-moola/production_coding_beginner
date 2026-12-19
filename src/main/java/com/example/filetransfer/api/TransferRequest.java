package com.example.filetransfer.api;

import jakarta.validation.constraints.NotBlank;

/** Body of {@code POST /api/transfers}. */
public record TransferRequest(
        @NotBlank String from, @NotBlank String to, boolean overwrite) {}
