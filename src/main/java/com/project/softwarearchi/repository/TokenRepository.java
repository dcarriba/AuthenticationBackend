package com.project.softwarearchi.repository;

import com.project.softwarearchi.model.Token;
import com.project.softwarearchi.model.Identity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface TokenRepository extends CrudRepository<Token, String> {
    List<Token> findByIdentity(Identity identity);

}