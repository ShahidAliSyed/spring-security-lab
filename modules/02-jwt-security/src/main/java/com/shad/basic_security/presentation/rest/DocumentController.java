package com.shad.basic_security.presentation.rest;

import com.shad.basic_security.application.document.CreateDocumentRequest;
import com.shad.basic_security.application.document.DocumentApplicationService;
import com.shad.basic_security.application.document.DocumentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/jwt-security")
public class DocumentController {

    private final DocumentApplicationService documentApplicationService;

    public DocumentController(DocumentApplicationService documentApplicationService) {
        this.documentApplicationService = documentApplicationService;
    }

    @GetMapping("/documents")
    public List<DocumentResponse> getDocuments(Authentication authentication) {
        return documentApplicationService.getDocuments(authentication.getName());
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(documentApplicationService.getDocument(id, authentication.getName()));
    }

    @PostMapping("/documents")
    public ResponseEntity<DocumentResponse> uploadDocument(@Valid @RequestBody CreateDocumentRequest request,
                                                           Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentApplicationService.createDocument(request, authentication.getName()));
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id, Authentication authentication) {
        documentApplicationService.deleteDocument(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
