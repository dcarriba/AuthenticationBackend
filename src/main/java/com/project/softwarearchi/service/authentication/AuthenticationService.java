package com.project.softwarearchi.service.authentication;

import com.project.softwarearchi.entity.credential.AdminCredential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.entity.Token;
import com.project.softwarearchi.entity.credential.UserCredential;
import com.project.softwarearchi.entity.authority.PasswordAuthority;
import com.project.softwarearchi.model.Group;
import com.project.softwarearchi.repository.IdentityRepository;
import com.project.softwarearchi.repository.TokenRepository;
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
    private TokenRepository tokenRepository;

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
