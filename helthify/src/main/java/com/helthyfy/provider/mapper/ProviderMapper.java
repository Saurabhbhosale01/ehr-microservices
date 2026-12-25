package com.helthyfy.provider.mapper;

import com.helthyfy.provider.dto.ProviderDto;
import com.helthyfy.provider.entity.Provider;
import org.springframework.stereotype.Component;

@Component
public class ProviderMapper {

    public ProviderDto toDto(Provider provider) {
        return new ProviderDto(
                provider.getUuid(),
                provider.getFirstName(),
                provider.getLastName(),
                provider.getSpecialty(),
                provider.getLicenseNumber(),
                provider.getEmail(),
                provider.getPhone(),
                provider.getCreatedAt(),
                provider.getUpdatedAt());
    }

    public Provider toEntity(ProviderDto dto) {
        return Provider.builder()
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .specialty(dto.specialty())
                .licenseNumber(dto.licenseNumber())
                .email(dto.email())
                .phone(dto.phone())
                .build();
    }

    public Provider updateEntity(Provider provider, ProviderDto dto) {
        provider.setFirstName(dto.firstName());
        provider.setLastName(dto.lastName());
        provider.setSpecialty(dto.specialty());
        provider.setLicenseNumber(dto.licenseNumber());
        provider.setEmail(dto.email());
        provider.setPhone(dto.phone());
        return provider;
    }
}
