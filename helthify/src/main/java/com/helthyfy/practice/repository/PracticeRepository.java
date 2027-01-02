package com.helthyfy.practice.repository;

import com.helthyfy.practice.dto.PracticeStatus;
import com.helthyfy.practice.entity.Practice;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PracticeRepository extends JpaRepository<Practice, Long> {

    Optional<Practice> findByUuid(UUID uuid);

    boolean existsBySchemaName(String schemaName);

    // Used by SecurityConfig: a realm is trusted only if it belongs to an ACTIVE practice.
    boolean existsBySchemaNameAndStatus(String schemaName, PracticeStatus status);
}
