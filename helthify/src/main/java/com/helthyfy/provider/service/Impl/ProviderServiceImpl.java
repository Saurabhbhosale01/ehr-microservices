package com.helthyfy.provider.service.Impl;

import com.helthyfy.provider.dto.ProviderDto;
import com.helthyfy.provider.dto.Specialty;
import com.helthyfy.provider.entity.Provider;
import com.helthyfy.provider.exception.LicenseNumberAlreadyExistsException;
import com.helthyfy.provider.exception.ProviderEmailAlreadyExistsException;
import com.helthyfy.provider.exception.ProviderNotFoundException;
import com.helthyfy.provider.mapper.ProviderMapper;
import com.helthyfy.provider.repository.ProviderRepository;
import com.helthyfy.provider.service.ProviderService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderMapper providerMapper;

    @Override
    public ProviderDto createProvider(ProviderDto providerDto) {
        if (providerRepository.existsByEmail(providerDto.email())) {
            throw new ProviderEmailAlreadyExistsException();
        }
        if (providerRepository.existsByLicenseNumber(providerDto.licenseNumber())) {
            throw new LicenseNumberAlreadyExistsException();
        }
        Provider savedProvider = providerRepository.save(providerMapper.toEntity(providerDto));
        return providerMapper.toDto(savedProvider);
    }

    @Override
    public ProviderDto updateProvider(UUID uuid, ProviderDto providerDto) {
        Provider provider = findProvider(uuid);
        if (providerRepository.existsByEmailAndUuidNot(providerDto.email(), uuid)) {
            throw new ProviderEmailAlreadyExistsException();
        }
        if (providerRepository.existsByLicenseNumberAndUuidNot(providerDto.licenseNumber(), uuid)) {
            throw new LicenseNumberAlreadyExistsException();
        }
        providerMapper.updateEntity(provider, providerDto);
        return providerMapper.toDto(providerRepository.save(provider));
    }

    @Override
    public ProviderDto getProvider(UUID uuid) {
        return providerMapper.toDto(findProvider(uuid));
    }

    @Override
    public Page<ProviderDto> getProviders(Specialty specialty, Pageable pageable) {
        Page<Provider> providers = specialty == null
                ? providerRepository.findByArchiveFalse(pageable)
                : providerRepository.findByArchiveFalseAndSpecialty(specialty, pageable);
        return providers.map(providerMapper::toDto);
    }

    @Override
    public void archiveProvider(UUID uuid) {
        Provider provider = findProvider(uuid);
        provider.setArchive(true);
        providerRepository.save(provider);
    }

    private Provider findProvider(UUID uuid) {
        return providerRepository.findByUuid(uuid)
                .orElseThrow(() -> new ProviderNotFoundException(uuid));
    }
}
