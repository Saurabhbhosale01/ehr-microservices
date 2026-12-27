package com.helthyfy.practice.service;

import com.helthyfy.practice.dto.PracticeDto;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PracticeService {

    PracticeDto createPractice(PracticeDto practiceDto);

    PracticeDto getPractice(UUID uuid);

    Page<PracticeDto> getPractices(Pageable pageable);
}
