package com.veripath.repository;

import com.veripath.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserPreferenceRepository
        extends JpaRepository<UserPreference, UUID> {

    Optional<UserPreference> findByUser_Id(UUID userId);
}