package org.nextples.gitlabadapterservice.api.advice;

import org.nextples.gitlabadapterservice.api.dto.response.ErrorResponse;
import org.nextples.gitlabadapterservice.common.util.ErrorCodes;
import org.nextples.gitlabadapterservice.common.util.MessageCatalog;
import org.nextples.gitlabadapterservice.common.util.RequestAttributeNames;
import org.nextples.gitlabadapterservice.domain.exception.GitLabClientException;
import org.nextples.gitlabadapterservice.domain.exception.PipelineCreationException;
import org.nextples.gitlabadapterservice.domain.exception.ResourceNotFoundException;
import org.nextples.gitlabadapterservice.domain.exception.WebhookValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCodes.BAD_REQUEST,
                MessageCatalog.BAD_REQUEST,
                details,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ErrorCodes.BAD_REQUEST,
                MessageCatalog.BAD_REQUEST,
                exception.getMessage(),
                request
        );
    }

    @ExceptionHandler(PipelineCreationException.class)
    public ResponseEntity<ErrorResponse> handlePipelineCreationException(
            PipelineCreationException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                exception.getStatus(),
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getDetails(),
                request
        );
    }

    @ExceptionHandler(GitLabClientException.class)
    public ResponseEntity<ErrorResponse> handleGitLabClientException(
            GitLabClientException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                exception.getStatus(),
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getDetails(),
                request
        );
    }

    @ExceptionHandler(WebhookValidationException.class)
    public ResponseEntity<ErrorResponse> handleWebhookValidationException(
            WebhookValidationException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                exception.getStatus(),
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getDetails(),
                request
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                exception.getStatus(),
                exception.getErrorCode(),
                exception.getMessage(),
                exception.getDetails(),
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCodes.GITLAB_SERVER_ERROR,
                MessageCatalog.INTERNAL_SERVER_ERROR,
                exception.getMessage(),
                request
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus httpStatus,
            String code,
            String message,
            String details,
            HttpServletRequest request
    ) {
        ErrorResponse response = ErrorResponse.builder()
                .code(code)
                .message(message)
                .details(details)
                .timestamp(Instant.now())
                .correlationId((String) request.getAttribute(RequestAttributeNames.CORRELATION_ID))
                .build();
        return ResponseEntity.status(httpStatus).body(response);
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
    }
}
