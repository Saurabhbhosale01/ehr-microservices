package com.helthyfy.practice.controller;

import com.helthyfy.common.config.AppController;
import com.helthyfy.common.config.Response;
import com.helthyfy.common.dto.ResponseCode;
import com.helthyfy.practice.dto.PracticeDto;
import com.helthyfy.practice.service.PracticeService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/practices")
@RequiredArgsConstructor
public class PracticeController extends AppController {

    private final PracticeService practiceService;

    @PostMapping
    public ResponseEntity<Response> createPractice(@Valid @RequestBody PracticeDto practiceDto) {
        return data(ResponseCode.PRACTICE_CREATED, practiceService.createPractice(practiceDto));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Response> getPractice(@PathVariable UUID uuid) {
        return data(ResponseCode.PRACTICE_FOUND, practiceService.getPractice(uuid));
    }

    @GetMapping
    public ResponseEntity<Response> getPractices(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return data(new PagedModel<>(practiceService.getPractices(pageable)));
    }
}
