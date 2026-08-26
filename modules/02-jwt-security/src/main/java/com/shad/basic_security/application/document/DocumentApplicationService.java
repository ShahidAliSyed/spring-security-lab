package com.shad.basic_security.application.document;

import com.shad.basic_security.domain.model.Document;
import com.shad.basic_security.domain.model.Users;
import com.shad.basic_security.infrastructure.persistence.DocumentRepository;
import com.shad.basic_security.infrastructure.persistence.DocumentShareRepository;
import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DocumentApplicationService {

    private final DocumentRepository documentRepository;
    private final DocumentShareRepository documentShareRepository;
    private final UsersRepository usersRepository;

    public DocumentApplicationService(DocumentRepository documentRepository,
                                      DocumentShareRepository documentShareRepository,
                                      UsersRepository usersRepository) {
        this.documentRepository = documentRepository;
        this.documentShareRepository = documentShareRepository;
        this.usersRepository = usersRepository;
    }

    public List<DocumentResponse> getDocuments(String authenticatedEmail) {
        Users currentUser = getCurrentUser(authenticatedEmail);
        List<Document> documents = isAdmin(currentUser)
                ? documentRepository.findAll()
                : documentRepository.findByOwnerIdOrderByCreatedAtDesc(currentUser.getId());
        return documents.stream().map(DocumentResponse::from).toList();
    }

    public DocumentResponse getDocument(Long id, String authenticatedEmail) {
        Users currentUser = getCurrentUser(authenticatedEmail);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        if (!canAccessDocument(currentUser, document)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this document");
        }

        return DocumentResponse.from(document);
    }

    public DocumentResponse createDocument(CreateDocumentRequest request, String authenticatedEmail) {
        Users currentUser = getCurrentUser(authenticatedEmail);
        Document document = new Document(
                currentUser.getId(),
                request.fileName(),
                request.documentType(),
                request.description(),
                request.storagePath());

        return DocumentResponse.from(documentRepository.save(document));
    }

    public void deleteDocument(Long id, String authenticatedEmail) {
        Users currentUser = getCurrentUser(authenticatedEmail);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));

        if (!isAdmin(currentUser) && !document.getOwnerId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot delete this document");
        }

        documentRepository.delete(document);
    }

    private Users getCurrentUser(String authenticatedEmail) {
        return usersRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));
    }

    private boolean canAccessDocument(Users currentUser, Document document) {
        return isAdmin(currentUser)
                || document.getOwnerId().equals(currentUser.getId())
                || documentShareRepository.existsByDocumentIdAndSharedWithRoleIgnoreCase(
                document.getId(),
                normalizeRole(currentUser.getRole()));
    }

    private boolean isAdmin(Users user) {
        return normalizeRole(user.getRole()).equals("ROLE_ADMIN");
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required");
        }
        String trimmedRole = role.trim().toUpperCase();
        return trimmedRole.startsWith("ROLE_") ? trimmedRole : "ROLE_" + trimmedRole;
    }
}
