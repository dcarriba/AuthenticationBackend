package com.project.softwarearchi.service;

import com.project.softwarearchi.entity.Authority;
import com.project.softwarearchi.entity.Credential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.repository.AuthorityRepository;
import com.project.softwarearchi.repository.CredentialRepository;
import com.project.softwarearchi.repository.IdentityRepository;
import com.project.softwarearchi.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * The {@link AuthenticationService} class is a service to handle authentication operations.
 */
@Service
public class AuthenticationService {
    @Autowired
    private IdentityRepository identityRepository;
    
    @Autowired
    private AuthorityRepository authorityRepository;
    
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
        if (credentialRepository.existsById(credential.getCredential())) {
            throw new IllegalArgumentException("User already exists");
        }
        
        // Create and save credential
        Credential savedCredential = credentialRepository.save(credential);
        
        // Create and save authority
        Authority authority = new Authority(password);
        Authority savedAuthority = authorityRepository.save(authority);
        
        // Create and save identity with relationships
        Identity identity = new Identity(credential.getCredential());
        identity.setCredential(savedCredential);
        identity.setAuthority(savedAuthority);
        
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
        Optional<Identity> identityOpt = identityRepository.findByCredential_Credential(credential.getCredential());
        
        if (identityOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Identity identity = identityOpt.get();
        Authority authority = identity.getAuthority();
        
        if (authority == null || !authority.verifyPassword(password)) {
            return Optional.empty();
        }
        
        Token token = new Token(identity);
        tokenRepository.save(token);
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
        return identityRepository.findByCredential_Credential(credential.getCredential());
    }
}
