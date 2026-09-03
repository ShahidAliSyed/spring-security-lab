package com.shad.refresh_token_security.infrastructure.persistence;

import com.shad.refresh_token_security.domain.model.RefreshTokenRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenRecord, Long> {
    Optional<RefreshTokenRecord> findByTokenId(String tokenId);
}
