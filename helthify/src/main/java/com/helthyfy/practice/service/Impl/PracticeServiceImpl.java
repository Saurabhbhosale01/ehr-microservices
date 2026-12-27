package com.helthyfy.practice.service.Impl;

import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.common.exception.HelthifyException;
import com.helthyfy.practice.dto.PracticeDto;
import com.helthyfy.practice.entity.Practice;
import com.helthyfy.practice.mapper.PracticeMapper;
import com.helthyfy.practice.repository.PracticeRepository;
import com.helthyfy.practice.service.PracticeService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PracticeServiceImpl implements PracticeService {

    private final PracticeRepository practiceRepository;
    private final PracticeMapper practiceMapper;

    @Override
    public PracticeDto createPractice(PracticeDto practiceDto) {
        if (practiceRepository.existsByName(practiceDto.name())) {
            throw new HelthifyException(ResponseCode.PRACTICE_NAME_ALREADY_EXISTS);
        }
        Practice savedPractice = practiceRepository.save(practiceMapper.toEntity(practiceDto));
        return practiceMapper.toDto(savedPractice);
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
