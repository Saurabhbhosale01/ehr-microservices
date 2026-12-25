package com.helthyfy.provider.repository;

import com.helthyfy.provider.dto.Specialty;
import com.helthyfy.provider.entity.Provider;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRepository extends JpaRepository<Provider, Long> {

    Optional<Provider> findByUuid(UUID uuid);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUuidNot(String email, UUID uuid);

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumberAndUuidNot(String licenseNumber, UUID uuid);

    Page<Provider> findByArchiveFalse(Pageable pageable);

    Page<Provider> findByArchiveFalseAndSpecialty(Specialty specialty, Pageable pageable);
}
