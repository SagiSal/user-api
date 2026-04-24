package com.sagisa.userapi.dto.error;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorResponse {
    private String message;
    private int errorCode;
    private LocalDateTime timestamp;
}