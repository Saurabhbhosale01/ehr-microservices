package com.helthyfy.practice.service.Impl;

import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.common.exception.HelthifyException;
import com.helthyfy.common.tenant.SchemaService;
import com.helthyfy.keycloak.RealmService;
import com.helthyfy.practice.dto.PracticeDto;
import com.helthyfy.practice.dto.PracticeStatus;
import com.helthyfy.practice.entity.Practice;
import com.helthyfy.practice.mapper.PracticeMapper;
import com.helthyfy.practice.repository.PracticeRepository;
import com.helthyfy.practice.service.PracticeService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PracticeServiceImpl implements PracticeService {

    private final PracticeRepository practiceRepository;
    private final PracticeMapper practiceMapper;
    private final SchemaService schemaService;
    private final RealmService realmService;

    @Override
    public PracticeDto createPractice(PracticeDto practiceDto) {
        String schemaName = schemaService.toSchemaName(practiceDto.name());
        if (practiceRepository.existsBySchemaName(schemaName)) {
            throw new HelthifyException(ResponseCode.PRACTICE_NAME_ALREADY_EXISTS);
        }

        Practice practice = practiceMapper.toEntity(practiceDto);
        practice.setSchemaName(schemaName);
        practice.setStatus(PracticeStatus.CREATING);
        practice = practiceRepository.save(practice);

        try {
            // Create a separate database schema for the new practice to keep its data isolated from other practices.
            schemaService.createSchema(schemaName);
            // Create a dedicated Keycloak realm for the practice to manage its users, clients, roles, and authentication independently.
            realmService.createRealm(schemaName,practice.getName());
        } catch (Exception ex) {
            log.error("Setup failed for practice {}", schemaName, ex);
            practice.setStatus(PracticeStatus.FAILED);
            practiceRepository.save(practice);
            throw new HelthifyException(ResponseCode.PRACTICE_SETUP_FAILED);
        }

        practice.setStatus(PracticeStatus.ACTIVE);
        return practiceMapper.toDto(practiceRepository.save(practice));
    }

    @Override
    public PracticeDto getPractice(UUID uuid) {
        return practiceRepository.findByUuid(uuid)
                .map(practiceMapper::toDto)
                .orElseThrow(() -> new HelthifyException(ResponseCode.PRACTICE_NOT_FOUND));
    }

    @Override
    public Page<PracticeDto> getPractices(Pageable pageable) {
        return practiceRepository.findAll(pageable).map(practiceMapper::toDto);
    }
}
