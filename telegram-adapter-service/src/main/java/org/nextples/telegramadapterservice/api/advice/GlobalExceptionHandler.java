package org.nextples.telegramadapterservice.api.advice;

import jakarta.servlet.http.HttpServletRequest;
import org.nextples.telegramadapterservice.api.dto.response.ErrorResponse;
import org.nextples.telegramadapterservice.common.util.ErrorMessageCatalog;
import org.nextples.telegramadapterservice.common.util.TelegramHeaderNames;
import org.nextples.telegramadapterservice.domain.exception.TelegramDeliveryException;
import org.nextples.telegramadapterservice.domain.exception.WebhookAuthenticationException;
import org.nextples.telegramadapterservice.domain.exception.WebhookValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebhookAuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleWebhookAuthenticationException(
            WebhookAuthenticationException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(error("WEBHOOK_AUTH_FAILED", exception.getMessage(), request));
    }

    @ExceptionHandler(WebhookValidationException.class)
    public ResponseEntity<ErrorResponse> handleWebhookValidationException(
            WebhookValidationException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.badRequest().body(error("WEBHOOK_VALIDATION_FAILED", exception.getMessage(), request));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.badRequest().body(error("INVALID_REQUEST", ErrorMessageCatalog.MALFORMED_WEBHOOK_PAYLOAD, request));
    }

    @ExceptionHandler(TelegramDeliveryException.class)
    public ResponseEntity<ErrorResponse> handleTelegramDeliveryException(
            TelegramDeliveryException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(error("TELEGRAM_DELIVERY_FAILED", ErrorMessageCatalog.FAILED_TO_DELIVER_TELEGRAM_MESSAGE, request));
    }

    private ErrorResponse error(String code, String message, HttpServletRequest request) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .correlationId(request.getHeader(TelegramHeaderNames.X_CORRELATION_ID))
                .build();
    }
}
