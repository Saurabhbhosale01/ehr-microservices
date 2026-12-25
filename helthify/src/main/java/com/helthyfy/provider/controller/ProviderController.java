package com.helthyfy.provider.controller;

import com.helthyfy.common.config.AppController;
import com.helthyfy.common.config.Response;
import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.provider.dto.ProviderDto;
import com.helthyfy.provider.dto.Specialty;
import com.helthyfy.provider.service.ProviderService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/providers")
@RequiredArgsConstructor
public class ProviderController extends AppController {

    private final ProviderService providerService;

    @PostMapping
    public ResponseEntity<Response> createProvider(@Valid @RequestBody ProviderDto providerDto) {
        return data(ResponseCode.PROVIDER_CREATED, providerService.createProvider(providerDto));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Response> getProvider(@PathVariable UUID uuid) {
        return data(ResponseCode.PROVIDER_FOUND, providerService.getProvider(uuid));
    }

    @GetMapping
    public ResponseEntity<Response> getProviders(
            @RequestParam(required = false) Specialty specialty,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return data(new PagedModel<>(providerService.getProviders(specialty, pageable)));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<Response> updateProvider(@PathVariable UUID uuid,
                                                   @Valid @RequestBody ProviderDto providerDto) {
        return data(ResponseCode.PROVIDER_UPDATED, providerService.updateProvider(uuid, providerDto));
    }

    @PatchMapping("/{uuid}/archive")
    public ResponseEntity<Response> archiveProvider(@PathVariable UUID uuid) {
        providerService.archiveProvider(uuid);
        return success(ResponseCode.PROVIDER_ARCHIVED);
    }
}
