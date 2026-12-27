package com.helthyfy.practice.mapper;

import com.helthyfy.practice.dto.PracticeDto;
import com.helthyfy.practice.entity.Practice;
import org.springframework.stereotype.Component;

@Component
public class PracticeMapper {

    public PracticeDto toDto(Practice practice) {
        return new PracticeDto(
                practice.getUuid(),
                practice.getName(),
                practice.getEmail(),
                practice.getPhone(),
                practice.getCreatedAt(),
                practice.getUpdatedAt());
    }

    public Practice toEntity(PracticeDto dto) {
        return Practice.builder()
                .name(dto.name())
                .email(dto.email())
                .phone(dto.phone())
                .build();
    }
}
