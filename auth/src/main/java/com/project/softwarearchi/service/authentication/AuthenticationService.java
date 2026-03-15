package com.project.softwarearchi.service.authentication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.project.softwarearchi.entity.VerificationToken;
import com.project.softwarearchi.entity.credential.AdminCredential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.entity.credential.UserCredential;
import com.project.softwarearchi.entity.authority.PasswordAuthority;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.repository.IdentityRepository;
import com.project.softwarearchi.utils.StringVerificator;
import com.project.softwarearchi.repository.TokenRepository;
import com.project.softwarearchi.repository.VerificationTokenRepository;
import com.project.softwarearchi.service.event.EventPublisherService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The {@link AuthenticationService} class is a service to handle authentication operations.
 */
@Service
@Transactional
public class AuthenticationService {
    private final IdentityRepository identityRepository;
    private final TokenRepository tokenRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final EventPublisherService eventPublisher;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);

    public AuthenticationService(
            IdentityRepository identityRepository,
            TokenRepository tokenRepository,
            VerificationTokenRepository verificationTokenRepository,
            EventPublisherService eventPublisher,
            PasswordEncoder passwordEncoder) {
        this.identityRepository = identityRepository;
        this.tokenRepository = tokenRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.eventPublisher = eventPublisher;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean verifyEmail(String tokenId, String tokenClear) {
        Optional<VerificationToken> tokenOpt = verificationTokenRepository.findByTokenId(tokenId);

        if (tokenOpt.isEmpty()) {
            logger.warn("Email verification failed - token not found: tokenId={}", tokenId);
            return false;
        }

        VerificationToken verificationToken = tokenOpt.get();

        if (verificationToken.isConsumed()) {
            logger.info("Email verification idempotent - token already consumed: tokenId={}", tokenId);
            return true;
        }

        if (verificationToken.isExpired()) {
            logger.warn("Email verification failed - token expired: tokenId={}", tokenId);
            verificationTokenRepository.delete(verificationToken);
            return false;
        }

        if (!passwordEncoder.matches(tokenClear, verificationToken.getTokenHash())) {
            logger.warn("Email verification failed - invalid token: tokenId={}", tokenId);
            return false;
        }

        Optional<Identity> identityOpt = identityRepository.findById(verificationToken.getUserId());
        if (identityOpt.isPresent()) {
            Identity identity = identityOpt.get();
            identity.setVerified(true);
            eventPublisher.publishEmailVerified(identity.getUid());
            identityRepository.save(identity);

            verificationToken.setConsumed(true);
            verificationTokenRepository.save(verificationToken);

            logger.info("Email verified: userId={}", identity.getUid());
            return true;
        }

        return false;
    }

    private Identity buildIdentity(String username, String email, String password, Group group) {
        Identity identity = new Identity(username);
        identity.setEmail(email);
        new PasswordAuthority(identity, passwordEncoder.encode(password));
        if (group == Group.ADMIN) {
            new AdminCredential(identity);
        } else {
            new UserCredential(identity);
        }
        return identityRepository.save(identity);
    }

    private void issueVerificationToken(Identity identity) {
        String tokenClear = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken(
                identity.getUid(),
                passwordEncoder.encode(tokenClear)
        );
        verificationTokenRepository.save(verificationToken);
        eventPublisher.publishUserRegistered(
                identity.getUid(),
                identity.getEmail(),
                verificationToken.getTokenId(),
                tokenClear
        );
    }

    public Identity selfRegister(String username, String email, String password) {

        logger.info("Self-registration attempt: username={}, email={}", username, email);

        if (!StringVerificator.isValidUsername(username))
            throw new IllegalArgumentException("Invalid username format");
        if (!StringVerificator.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email format");
        if (!StringVerificator.isValidPassword(password))
            throw new IllegalArgumentException("Password must be at least 8 characters with a special character");
        if (identityRepository.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Username already exists");
        if (identityRepository.findByEmail(email).isPresent())
            throw new IllegalArgumentException("Email already exists");
        Identity identity = buildIdentity(username, email, password, Group.USER);
        identity.setVerified(false);
        issueVerificationToken(identity);
        logger.info("User self-registered: username={}, uid={}", identity.getUsername(), identity.getUid());
        return identity;
    }

    public Identity adminRegister(String username, String email, String password, String groupStr) {
        logger.info("Admin registration attempt: username={}, email={}, group={}", username, email, groupStr);
        if (groupStr == null) {
            throw new IllegalArgumentException("Group is required");
        }

        Group group;
        try {
            group = Group.valueOf(groupStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid group. Valid values: USER, ADMIN");
        }

        if (!StringVerificator.isValidUsername(username))
            throw new IllegalArgumentException("Invalid username format");
        if (!StringVerificator.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email format");
        if (!StringVerificator.isValidPassword(password))
            throw new IllegalArgumentException("Password must be at least 8 characters with a special character");
        if (identityRepository.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Username already exists");
        if (identityRepository.findByEmail(email).isPresent())
            throw new IllegalArgumentException("Email already exists");
        Identity identity = buildIdentity(username, email, password, group);
        identity.setVerified(true);
        logger.info("User registered by admin: username={}, uid={}, group={}", identity.getUsername(), identity.getUid(), group);
        return identity;
    }

    /**
     * Authenticates user and generates token.
     *
     * @param username The username given by the user.
     * @param password The password given by the user.
     * @return The generated token.
     */
    public Optional<Token> authenticate(String username, String password) {
        logger.info("Login attempt: username={}", username);
        Optional<Identity> identityOpt = identityRepository.findByUsername(username);
        
        if (identityOpt.isEmpty()) {
            logger.warn("Login failed - unknown username: username={}", username);
            return Optional.empty();
        }
        
        Identity identity = identityOpt.get();
        PasswordAuthority authority = identity.getAuthorities().stream()
                .filter(auth -> auth instanceof PasswordAuthority)
                .map(auth -> (PasswordAuthority) auth)
                .findFirst()
                .orElse(null);
        
        if (authority == null || !passwordEncoder.matches(password, authority.getHashedPassword())) {
            logger.warn("Login failed - invalid password: username={}", username);
            return Optional.empty();
        }

        if (!identity.isVerified()) {
            List<VerificationToken> existingTokens = verificationTokenRepository.findByUserId(identity.getUid());
            boolean hasValidToken = existingTokens.stream().anyMatch(t -> !t.isExpired());

            if (hasValidToken) {
                logger.warn("Login blocked - account not verified: username={}", username);
                throw new IllegalStateException("Account not verified. Please check your email.");
            } else {
                existingTokens.forEach(verificationTokenRepository::delete);

                String tokenClear = UUID.randomUUID().toString();
                String tokenHash = passwordEncoder.encode(tokenClear);
                VerificationToken newToken = new VerificationToken(identity.getUid(), tokenHash);
                verificationTokenRepository.save(newToken);

                eventPublisher.publishUserRegistered(
                        identity.getUid(),
                        identity.getEmail(),
                        newToken.getTokenId(),
                        tokenClear
                );
                logger.info("Verification email resent - expired token: username={}, email={}", username, identity.getEmail());

                throw new IllegalStateException("Verification link expired. A new verification email has been sent to " + identity.getEmail() + ".");
            }
        }

        Token token = new Token(identity);
        logger.info("Login successful: username={}", username);

        return Optional.of(token);
    }

    /**
     * Validates a token.
     *
     * @return If the token is valid.
     */
    @Transactional(readOnly = true)
    public boolean validateToken(String tokenValue) {
        return tokenRepository.findById(tokenValue)
                .map(Token::isValid)
                .orElse(false);
    }

    /**
     * Gets the identity from a token
     *
     * @param tokenValue The token value.
     */
    @Transactional(readOnly = true)
    public Optional<Identity> getIdentityFromToken(String tokenValue) {
        return tokenRepository.findById(tokenValue)
                .map(Token::getIdentity);
    }

    /**
     * Logouts the user (i.e. invalidates the token)
     *
     * @param tokenValue The token value.
     */
    public void logout(String tokenValue) {
        logger.info("Logout: token={}...", tokenValue.substring(0, Math.min(8, tokenValue.length())));
        tokenRepository.deleteById(tokenValue);
    }

    /**
     * Gets the identity using a username.
     *
     * @param username The username given by the user.
     */
    @Transactional(readOnly = true)
    public Optional<Identity> getIdentity(String username) {
        return identityRepository.findByUsername(username);
    }

    /**
     * Checks if the user with the given token has admin credentials.
     *
     * @param token The token
     * @return If user with the given token has admin credentials.
     */
    @Transactional(readOnly = true)
    public boolean isAdminToken(String token) {
        Optional<Identity> identity = getIdentityFromToken(token);
        return identity.isPresent() && identity.get().hasAdminCredential();
    }

    public boolean isVerified(String username){
        Optional<Identity> identity = getIdentity(username);
        if (identity.isPresent()){
            return identity.get().isVerified();
        }
        return  false;
    }
    /**
     * Deletes the identity using the username.
     *
     * @param username The username of the identity to delete.
     *
     * @return If user has been deleted or not.
     */
    public boolean deleteUser(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        Optional<Identity> identityOpt = getIdentity(username);
        if (identityOpt.isPresent()) {
            if (identityOpt.get().hasAdminCredential()) {
                throw new IllegalStateException("Admin users cannot be deleted");
            }
            identityRepository.delete(identityOpt.get());
            logger.info("User deleted: username={}", username);
            return true;
        }
        logger.warn("Delete failed - user not found: username={}", username);
        return false;
    }
}
