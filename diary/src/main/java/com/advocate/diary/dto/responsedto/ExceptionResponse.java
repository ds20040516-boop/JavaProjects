package com.advocate.diary.dto.responsedto;

import java.time.LocalDateTime;

public record ExceptionResponse(

        LocalDateTime timestamp,
        int statusCode,
        String error,
        String message,
        String path

) {

}
