package com.project.softwarearchi.service.authentication;

import com.project.softwarearchi.entity.VerificationToken;
import com.project.softwarearchi.entity.credential.AdminCredential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.entity.credential.UserCredential;
import com.project.softwarearchi.entity.authority.PasswordAuthority;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.repository.IdentityRepository;
import com.project.softwarearchi.repository.TokenRepository;
import com.project.softwarearchi.repository.VerificationTokenRepository;
import com.project.softwarearchi.service.event.EventPublisherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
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
    @Autowired
    private IdentityRepository identityRepository;

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Autowired
    private EventPublisherService eventPublisher;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();





    public Identity registerWithEmailVerification(String email, String password) {
        if (identityRepository.findByUsername(email).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        Identity identity = new Identity(email);
        identity.setEmail(email);
        identity.setVerified(false);

        new PasswordAuthority(identity, password);

        new UserCredential(identity);

        identity = identityRepository.save(identity);

        String tokenClear = UUID.randomUUID().toString();
        String tokenHash = passwordEncoder.encode(tokenClear);

        VerificationToken verificationToken = new VerificationToken(identity.getUid(), tokenHash);
        verificationTokenRepository.save(verificationToken);

        eventPublisher.publishUserRegistered(
                identity.getUid(),
                email,
                verificationToken.getTokenId(),
                tokenClear
        );

        return identity;
    }

    /**
     * Registers a new user with email verification and specific group.
     *
     * @param email Email of the user.
     * @param username Username of the user.
     * @param password Password of the user.
     * @param group Group to assign to the user.
     */
    public Identity registerWithEmailVerificationAndGroup(String email, String username, String password, Group group) {
        // Vérifier si l'email ou le username existe déjà
        if (identityRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        Identity identity = new Identity(username);
        identity.setEmail(email);
        identity.setVerified(false);

        new PasswordAuthority(identity, password);

        // Créer le credential selon le groupe
        if (group == Group.USER) {
            new UserCredential(identity);
        } else if (group == Group.ADMIN) {
            new AdminCredential(identity);
        }

        identity = identityRepository.save(identity);

        // Générer un token de vérification
        String tokenClear = UUID.randomUUID().toString();
        String tokenHash = passwordEncoder.encode(tokenClear);

        VerificationToken verificationToken = new VerificationToken(identity.getUid(), tokenHash);
        verificationTokenRepository.save(verificationToken);

        // Publier l'événement UserRegistered
        eventPublisher.publishUserRegistered(
                identity.getUid(),
                email,
                verificationToken.getTokenId(),
                tokenClear
        );

        return identity;
    }

    public boolean verifyEmail(String tokenId, String tokenClear) {
        Optional<VerificationToken> tokenOpt = verificationTokenRepository.findByTokenId(tokenId);

        if (tokenOpt.isEmpty()) {
            return false;
        }

        VerificationToken verificationToken = tokenOpt.get();

        if (verificationToken.isExpired()) {
            verificationTokenRepository.delete(verificationToken);
            return false;
        }

        if (!passwordEncoder.matches(tokenClear, verificationToken.getTokenHash())) {
            return false;
        }

        Optional<Identity> identityOpt = identityRepository.findById(verificationToken.getUserId());
        if (identityOpt.isPresent()) {
            Identity identity = identityOpt.get();
            identity.setVerified(true);
            identityRepository.save(identity);

            verificationTokenRepository.delete(verificationToken);

            return true;
        }

        return false;
    }

    /**
     * Registers a new user with a specific group, email, and marks the account as already verified.
     * No verification email is sent.
     *
     * @param email    Email of the user.
     * @param username Username of the user.
     * @param password Password of the user.
     * @param group    Group to assign to the user.
     */
    public Identity registerWithGroupVerified(String email, String username, String password, Group group) {
        if (identityRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        Identity identity = new Identity(username);
        identity.setEmail(email);
        identity.setVerified(true);

        new PasswordAuthority(identity, password);

        if (group == Group.USER) {
            new UserCredential(identity);
        } else if (group == Group.ADMIN) {
            new AdminCredential(identity);
        }

        return identityRepository.save(identity);
    }

    /**
     * Registers a new user with credential and password.
     *
     * @param username Username given by the user.
     * @param password Password given by the user.
     */
    public Identity register(String username, String password) {
        if (identityRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        
        // Create identity and authority
        Identity identity = new Identity(username);
        new PasswordAuthority(identity, password);

        // Create default credential for the identity
        new UserCredential(identity);

        return identityRepository.save(identity);
    }

    /**
     * Registers a new user with credential, password and group.
     *
     * @param username Username given by the user.
     * @param password Password given by the user.
     * @param group Group to assign to the user.
     */
    public Identity registerWithGroup(String username, String password, Group group) {
        if (identityRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }

        Identity identity = new Identity(username);
        new PasswordAuthority(identity, password);

        if (group == Group.USER){
            new UserCredential(identity);
        } else if (group == Group.ADMIN)  {
            new AdminCredential(identity);
        }

        return identityRepository.save(identity);
    }

    /**
     * Authenticates user and generates token.
     *
     * @param username The username given by the user.
     * @param password The password given by the user.
     * @return The generated token.
     */
    public Optional<Token> authenticate(String username, String password) {
        Optional<Identity> identityOpt = identityRepository.findByUsername(username);
        
        if (identityOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Identity identity = identityOpt.get();
        PasswordAuthority authority = identity.getAuthorities().stream()
                .filter(auth -> auth instanceof PasswordAuthority)
                .map(auth -> (PasswordAuthority) auth)
                .findFirst()
                .orElse(null);
        
        if (authority == null || !authority.verify(password)) {
            return Optional.empty();
        }

        if (!identity.isVerified()) {
            List<VerificationToken> existingTokens = verificationTokenRepository.findByUserId(identity.getUid());
            boolean hasValidToken = existingTokens.stream().anyMatch(t -> !t.isExpired());

            if (hasValidToken) {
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

                throw new IllegalStateException("Verification link expired. A new verification email has been sent to " + identity.getEmail() + ".");
            }
        }

        Token token = new Token(identity);
        
        return Optional.of(token);
    }

    /**
     * Validates a token.
     *
     * @return If the token is valid.
     */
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
        tokenRepository.deleteById(tokenValue);
    }

    /**
     * Gets the identity using a username.
     *
     * @param username The username given by the user.
     */
    public Optional<Identity> getIdentity(String username) {
        return identityRepository.findByUsername(username);
    }

    /**
     * Checks if the user with the given token has admin credentials.
     *
     * @param token The token
     * @return If user with the given token has admin credentials.
     */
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
        Optional<Identity> identityOpt = getIdentity(username);
        if (identityOpt.isPresent()) {
            identityRepository.delete(identityOpt.get());
            return true;
        }
        return false;
    }
}
