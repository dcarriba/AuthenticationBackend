package com.project.softwarearchi.repository.authentication;

import com.project.softwarearchi.entity.authentication.Authority;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

public interface AuthorityRepository extends CrudRepository<@NonNull Authority, @NonNull Long> {
}
