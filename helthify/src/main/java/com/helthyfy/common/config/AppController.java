package com.helthyfy.common.config;

import com.helthyfy.common.dto.ResponseCode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

public abstract class AppController {

    @Autowired
    private HttpServletRequest httpServletRequest;

    @Value("${app.version:v1}")
    private String version;

    protected ResponseEntity<Response> data(Object entity) {
        return data(ResponseCode.ENTITY, entity);
    }

    protected ResponseEntity<Response> data(ResponseCode code, Object entity) {
        return build(code, code.getMessage(), entity);
    }

    // fields fill the %s placeholders in the code's message
    protected ResponseEntity<Response> success(ResponseCode code, String... fields) {
        return build(code, code.getMessage().formatted((Object[]) fields), null);
    }

    protected ResponseEntity<Response> error(ResponseCode code) {
        return build(code, code.getMessage(), null);
    }

    private ResponseEntity<Response> build(ResponseCode code, String message, Object entity) {
        return ResponseEntity.status(code.getStatus()).body(Response.builder()
                .code(code)
                .message(message)
                .data(entity)
                .path(httpServletRequest.getRequestURI())
                .requestId(UUID.randomUUID().toString())
                .version(version)
                .build());
    }
}
