package com.helthyfy.provider.service;

import com.helthyfy.provider.dto.ProviderDto;
import com.helthyfy.provider.dto.Specialty;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProviderService {

    ProviderDto createProvider(ProviderDto providerDto);

    ProviderDto updateProvider(UUID uuid, ProviderDto providerDto);

    ProviderDto getProvider(UUID uuid);

    // specialty is optional: null returns every specialty
    Page<ProviderDto> getProviders(Specialty specialty, Pageable pageable);

    void archiveProvider(UUID uuid);
}
