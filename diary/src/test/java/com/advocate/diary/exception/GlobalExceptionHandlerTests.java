package com.advocate.diary.exception;

import com.advocate.diary.dto.responsedto.ExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTests {

    @Test
    void doesNotExposeDatabaseDetailsForUnexpectedConstraintViolations() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/diary/cases");
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "database details", new SQLException("sensitive SQL Server diagnostic"));

        ResponseEntity<ExceptionResponse> response = new GlobalExceptionHandler()
                .handleDataIntegrityViolation(exception, request);

        assertFalse(response.getBody().message().contains("sensitive SQL Server diagnostic"));
    }
}