package eu.joel_rollny.auth_service.exceptions;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.*;

/**
 * This only covers exceptions thrown inside controllers.
 * Errors from the security filter chain (for example a failure in the introspection call at the gateway) never
 * reach @RestControllerAdvice. Those need an AuthenticationEntryPoint or a filter-level handler.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = error instanceof FieldError fe ? fe.getField() : error.getObjectName();
            String message = Objects.requireNonNullElse(error.getDefaultMessage(), "invalid");
            errors.merge(fieldName, message, (first, second) -> first + "; " + second);
        });

        logger.warn("Validation failed: {}", errors);
        return validationProblem("Invalid request body", errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation -> {
            String path = violation.getPropertyPath().toString();
            String name = path.substring(path.lastIndexOf('.') + 1); // "getGames.pageNumber" -> "pageNumber"
            errors.merge(name, violation.getMessage(), (first, second) -> first + "; " + second);
        });

        logger.warn("Constraint violation: {}", errors);
        return validationProblem("Invalid request parameters", errors);
    }

    private static ProblemDetail validationProblem(String detail, Map<String, String> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class})
    public ProblemDetail handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException exception) {
        logger.warn("MethodArgumentTypeMismatchException", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({NotFoundException.class})
    public ProblemDetail handleNotFoundException(NotFoundException exception) {
        logger.warn("NotFoundException {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ProblemDetail handleHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        logger.warn("HttpMessageNotReadableException", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    @ExceptionHandler({BadRequestException.class})
    public ProblemDetail handleBadRequestException(BadRequestException exception) {
        logger.warn("BadRequestException", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException exception) {
        logger.warn("Failed sign-in: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }

    @ExceptionHandler(DuplicateException.class)
    public ProblemDetail handleDuplicateException(DuplicateException exception) {
        logger.warn("DuplicateException: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        logger.warn("Data integrity violation", exception);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Request conflicts with existing data");
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ProblemDetail handleInvalidPasswordException(InvalidPasswordException exception) {
        logger.warn("Rejected a password change or email change: wrong current password");
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /**
     * Catch-all for any unhandled exceptions. Logs the exception and returns a generic 500 error to the client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(Exception exception) throws Exception {
        // Spring Security's filter chain turns this into a 403. Swallowing it here would make it a 500.
        if (exception instanceof AccessDeniedException) {
            throw exception;
        }

        // Spring's own exceptions (405, 415, 404 for unknown paths, ResponseStatusException, ...)
        // already know their status code, so keep it instead of reporting a 500.
        if (exception instanceof ErrorResponse errorResponse) {
            return ResponseEntity.status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(errorResponse.getBody());
        }

        // Anything else is a bug or an outage. Log everything, tell the client nothing.
        String errorId = UUID.randomUUID().toString();
        logger.error("Unhandled exception [errorId={}]", errorId, exception);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setProperty("errorId", errorId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }
}
