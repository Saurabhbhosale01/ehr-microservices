package com.helthyfy.patient.config;

import com.helthyfy.patient.dto.ResponseCode;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class Response {

    private final ResponseCode code;
    private final String message;
    private final Object data;
    private final String path;
    private final String requestId;
    private final String version;
}
