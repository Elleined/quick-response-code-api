package com.elleined.quickresponsecodeapi.exception;

import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController exceptionController = new ExceptionController();

    @Test
    void handleBadRequest_illegalArgumentException_returnsBadRequestTextPlain() {
        IllegalArgumentException ex = new IllegalArgumentException("invalid arg");

        ResponseEntity<String> response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertEquals("invalid arg", response.getBody());
    }

    @Test
    void handleBadRequest_writerException_returnsBadRequestTextPlain() {
        WriterException ex = new WriterException("writer error");

        ResponseEntity<String> response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertEquals("writer error", response.getBody());
    }

    @Test
    void handleBadRequest_nullMessage_returnsBadRequestWithNullBody() {
        IllegalArgumentException ex = new IllegalArgumentException();

        ResponseEntity<String> response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertNull(response.getBody());
    }

    @Test
    void handleNotFoundException_returnsBadRequestWithDescriptiveMessage() {
        NotFoundException ex = NotFoundException.getNotFoundInstance();

        ResponseEntity<String> response = exceptionController.handleNotFoundException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertEquals("No barcode or QR code found in the image", response.getBody());
    }

    @Test
    void handleConstraintViolationException_multipleViolations_returnsFormattedJsonList() {
        Set<ConstraintViolation<?>> violations = new LinkedHashSet<>();
        violations.add(mockViolation("generate.width", "must be greater than or equal to 1"));
        violations.add(mockViolation("generate.height", "must be less than or equal to 2000"));
        ConstraintViolationException ex = new ConstraintViolationException(violations);

        ResponseEntity<List<String>> response = exceptionController.handleConstraintViolationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(
                Set.of(
                        "generate.width: must be greater than or equal to 1",
                        "generate.height: must be less than or equal to 2000"
                ),
                Set.copyOf(response.getBody())
        );
    }

    @Test
    void handleConstraintViolationException_noViolations_returnsEmptyJsonList() {
        ConstraintViolationException ex = new ConstraintViolationException(Set.of());

        ResponseEntity<List<String>> response = exceptionController.handleConstraintViolationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void handleBadRequest_ioException_returnsBadRequestTextPlain() {
        IOException ex = new IOException("stream failure");

        ResponseEntity<String> response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(MediaType.TEXT_PLAIN, response.getHeaders().getContentType());
        assertEquals("stream failure", response.getBody());
    }

    private ConstraintViolation<?> mockViolation(String pathValue, String message) {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn(pathValue);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn(message);
        return violation;
    }
}
