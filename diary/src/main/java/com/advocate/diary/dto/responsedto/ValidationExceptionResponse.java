package com.advocate.diary.dto.responsedto;

import java.time.LocalDateTime;
import java.util.Map;

public record ValidationExceptionResponse(

        LocalDateTime timestamp,
        int statusCode,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors

) {}
