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
                practice.getAddressLine1(),
                practice.getAddressLine2(),
                practice.getCity(),
                practice.getState(),
                practice.getZipCode(),
                practice.getCountry(),
                practice.getStatus(),
                practice.getCreatedAt(),
                practice.getUpdatedAt());
    }

    public Practice toEntity(PracticeDto dto) {
        return Practice.builder()
                .name(dto.name())
                .email(dto.email())
                .phone(dto.phone())
                .addressLine1(dto.addressLine1())
                .addressLine2(dto.addressLine2())
                .city(dto.city())
                .state(dto.state())
                .zipCode(dto.zipCode())
                .country(dto.country())
                .build();
    }
}
