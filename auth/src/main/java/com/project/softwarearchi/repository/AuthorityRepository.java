package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.authority.Authority;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

public interface AuthorityRepository extends CrudRepository<@NonNull Authority, @NonNull Long> {
}
