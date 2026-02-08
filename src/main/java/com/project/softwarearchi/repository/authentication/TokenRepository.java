package com.project.softwarearchi.repository.authentication;

import com.project.softwarearchi.entity.authentication.Token;
import com.project.softwarearchi.entity.authentication.Identity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends CrudRepository<@NonNull Token, @NonNull String> {
    List<Token> findByIdentity(Identity identity);
    List<Token> findByIdentity_Uid(UUID uid);
    Optional<Token> findByTokenValue(String tokenValue);
    List<Token> findByExpiresAtAfter(LocalDateTime now);
    List<Token> findByIdentity_UidAndExpiresAtAfter(UUID uid, LocalDateTime now);
}
