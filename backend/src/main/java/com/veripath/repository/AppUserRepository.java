package com.veripath.repository;

import com.veripath.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByGoogleSubject(String googleSubject);

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByGoogleSubject(String googleSubject);
}