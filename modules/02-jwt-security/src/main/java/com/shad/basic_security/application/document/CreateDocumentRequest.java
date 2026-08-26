package com.shad.basic_security.application.document;

import jakarta.validation.constraints.NotBlank;

public record CreateDocumentRequest(
        @NotBlank(message = "File name is required") String fileName,
        @NotBlank(message = "Document type is required") String documentType,
        String description,
        String storagePath) {
}
