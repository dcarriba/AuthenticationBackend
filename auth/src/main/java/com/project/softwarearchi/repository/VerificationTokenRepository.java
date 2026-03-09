package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.VerificationToken;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VerificationTokenRepository extends CrudRepository<VerificationToken, String> {
    Optional<VerificationToken> findByTokenId(String tokenId);
    void deleteByTokenId(String tokenId);
    List<VerificationToken> findByUserId(UUID userId);
    List<VerificationToken> findByExpiresAtBefore(LocalDateTime now);
}