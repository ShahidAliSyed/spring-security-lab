package com.shad.basic_security.infrastructure.persistence;

import com.shad.basic_security.domain.model.DocumentShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentShareRepository extends JpaRepository<DocumentShare, Long> {
    boolean existsByDocumentIdAndSharedWithRoleIgnoreCase(Long documentId, String sharedWithRole);
}
