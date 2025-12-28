package com.example.client.error;

import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GrpcToHttpExceptionHandler {

    private static final Metadata.Key<String> ERROR_CODE_KEY =
            Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER);
    private static final Metadata.Key<String> ERROR_MESSAGE_KEY =
            Metadata.Key.of("error-message", Metadata.ASCII_STRING_MARSHALLER);

    @ExceptionHandler(StatusRuntimeException.class)
    public ResponseEntity<ApiError> handleStatusRuntimeException(StatusRuntimeException ex) {
        Status status = ex.getStatus();
        Metadata trailers = ex.getTrailers();

        String errorCode = trailers != null ? trailers.get(ERROR_CODE_KEY) : null;
        String message = trailers != null ? trailers.get(ERROR_MESSAGE_KEY) : null;

        if (message == null) {
            message = status.getDescription() != null ? status.getDescription() : status.getCode().name();
        }
        if (errorCode == null) {
            errorCode = mapStatusToDefaultCode(status.getCode());
        }

        HttpStatus httpStatus = mapStatusToHttp(status.getCode());
        ApiError body = new ApiError(errorCode, message);
        return ResponseEntity.status(httpStatus).body(body);
    }

    private HttpStatus mapStatusToHttp(Status.Code code) {
        return switch (code) {
            case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST;          // 400
            case NOT_FOUND -> HttpStatus.NOT_FOUND;                   // 404
            case ALREADY_EXISTS -> HttpStatus.CONFLICT;               // 409
            case PERMISSION_DENIED -> HttpStatus.FORBIDDEN;           // 403
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;          // 401
            case FAILED_PRECONDITION -> HttpStatus.PRECONDITION_FAILED; // 412
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;       // 503
            case DEADLINE_EXCEEDED -> HttpStatus.GATEWAY_TIMEOUT;     // 504
            default -> HttpStatus.INTERNAL_SERVER_ERROR;              // 500
        };
    }

    private String mapStatusToDefaultCode(Status.Code code) {
        return switch (code) {
            case INVALID_ARGUMENT -> "INVALID_ARGUMENT";
            case NOT_FOUND -> "NOT_FOUND";
            case ALREADY_EXISTS -> "ALREADY_EXISTS";
            case PERMISSION_DENIED -> "PERMISSION_DENIED";
            case UNAUTHENTICATED -> "UNAUTHENTICATED";
            case FAILED_PRECONDITION -> "FAILED_PRECONDITION";
            case UNAVAILABLE -> "UNAVAILABLE";
            case DEADLINE_EXCEEDED -> "DEADLINE_EXCEEDED";
            default -> "INTERNAL_ERROR";
        };
    }

    public record ApiError(String code, String message) {}
}
