package com.project.softwarearchi.service.authentication;

import com.project.softwarearchi.entity.authentication.Authority;
import com.project.softwarearchi.entity.authentication.Credential;
import com.project.softwarearchi.entity.authentication.Identity;
import com.project.softwarearchi.entity.authentication.Token;
import com.project.softwarearchi.repository.authentication.CredentialRepository;
import com.project.softwarearchi.repository.authentication.IdentityRepository;
import com.project.softwarearchi.repository.authentication.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * The {@link AuthenticationService} class is a service to handle authentication operations.
 */
@Service
@Transactional
public class AuthenticationService {
    @Autowired
    private IdentityRepository identityRepository;
    
    @Autowired
    private CredentialRepository credentialRepository;
    
    @Autowired
    private TokenRepository tokenRepository;

    /**
     * Registers a new user with credential and password.
     *
     * @param credential Credential given by the user.
     * @param password Password given by the user.
     */
    public Identity register(Credential credential, String password) {
        if (credentialRepository.findByCredential(credential.getCredential()).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        
        // Create identity with authority
        Identity identity = new Identity();
        Authority authority = new Authority(password);
        identity.setAuthority(authority);
        
        // Associate the identity to the credential
        identity.addCredential(credential);
        
        // Save
        return identityRepository.save(identity);
    }

    /**
     * Authenticates user and generates token.
     *
     * @param credential The credential given by the user.
     * @param password The password given by the user.
     * @return The generated token.
     */
    public Optional<Token> authenticate(Credential credential, String password) {
        Optional<Identity> identityOpt = identityRepository.findByCredentials_Credential(credential.getCredential());
        
        if (identityOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Identity identity = identityOpt.get();
        Authority authority = identity.getAuthority();
        
        if (authority == null || !authority.verifyPassword(password)) {
            return Optional.empty();
        }
        
        // Create token with the associated identity
        Token token = new Token(identity);
        
        // Save
        identityRepository.save(identity);
        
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
     * Gets the identity using a credential.
     *
     * @param credential The credential given by the user.
     */
    public Optional<Identity> getIdentity(Credential credential) {
        return identityRepository.findByCredentials_Credential(credential.getCredential());
    }
}
