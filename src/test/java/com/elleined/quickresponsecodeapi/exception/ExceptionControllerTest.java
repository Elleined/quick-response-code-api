package com.elleined.quickresponsecodeapi.exception;

import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionControllerTest {

    private final ExceptionController exceptionController = new ExceptionController();

    @Test
    void handleBadRequest_illegalArgumentException_returnsBadRequestProblemDetail() {
        IllegalArgumentException ex = new IllegalArgumentException("invalid arg");

        ProblemDetail response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("invalid arg", response.getDetail());
    }

    @Test
    void handleBadRequest_writerException_returnsBadRequestProblemDetail() {
        WriterException ex = new WriterException("writer error");

        ProblemDetail response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("writer error", response.getDetail());
    }

    @Test
    void handleBadRequest_nullMessage_returnsBadRequestWithNullDetail() {
        IllegalArgumentException ex = new IllegalArgumentException();

        ProblemDetail response = exceptionController.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertNull(response.getDetail());
    }

    @Test
    void handleIoException_returnsInternalServerErrorWithSanitizedMessage() {
        IOException ex = new IOException("/secret/internal/path failure");

        ProblemDetail response = exceptionController.handleIoException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.getStatus());
        assertEquals("Failed to process image", response.getDetail());
    }

    @Test
    void handleNotFoundException_returnsNotFoundWithDescriptiveMessage() {
        NotFoundException ex = NotFoundException.getNotFoundInstance();

        ProblemDetail response = exceptionController.handleNotFoundException(ex);

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatus());
        assertEquals("No barcode or QR code found in the image", response.getDetail());
    }

    @Test
    void handleMaxUploadSizeExceededException_returnsContentTooLargeProblemDetail() {
        MaxUploadSizeExceededException ex = new MaxUploadSizeExceededException(5_242_880L);

        ProblemDetail response = exceptionController.handleMaxUploadSizeExceededException(ex);

        assertEquals(HttpStatus.CONTENT_TOO_LARGE.value(), response.getStatus());
        assertEquals("Uploaded file exceeds the maximum allowed size", response.getDetail());
    }

    @Test
    void handleConstraintViolationException_multipleViolations_returnsFormattedErrorsProperty() {
        Set<ConstraintViolation<?>> violations = new LinkedHashSet<>();
        violations.add(mockViolation("generate.width", "must be greater than or equal to 1"));
        violations.add(mockViolation("generate.height", "must be less than or equal to 2000"));
        ConstraintViolationException ex = new ConstraintViolationException(violations);

        ProblemDetail response = exceptionController.handleConstraintViolationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Validation failed", response.getDetail());
        Map<String, Object> properties = response.getProperties();
        assertNotNull(properties);
        List<?> errors = assertInstanceOf(List.class, properties.get("errors"));
        assertEquals(2, errors.size());
        assertEquals(
                Set.of(
                        "generate.width: must be greater than or equal to 1",
                        "generate.height: must be less than or equal to 2000"
                ),
                Set.copyOf(errors)
        );
    }

    @Test
    void handleConstraintViolationException_noViolations_returnsEmptyErrorsList() {
        ConstraintViolationException ex = new ConstraintViolationException(Set.of());

        ProblemDetail response = exceptionController.handleConstraintViolationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
        assertEquals("Validation failed", response.getDetail());
        Map<String, Object> properties = response.getProperties();
        assertNotNull(properties);
        List<?> errors = assertInstanceOf(List.class, properties.get("errors"));
        assertTrue(errors.isEmpty());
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
