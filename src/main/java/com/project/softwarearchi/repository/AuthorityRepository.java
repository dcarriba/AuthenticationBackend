package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.Authority;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AuthorityRepository extends CrudRepository<@NonNull Authority, @NonNull Long> {
    Optional<Authority> findByHashedPassword(String hashedPassword);
}
