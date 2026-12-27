package com.helthyfy.common.exception;

import com.helthyfy.common.dto.ResponseCode;
import lombok.Getter;

@Getter
public class HelthifyException extends RuntimeException {

    private final ResponseCode code;

    public HelthifyException(ResponseCode code) {
        super(code.getMessage());
        this.code = code;
    }
}
