package com.example.server.user;

import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

@GrpcAdvice
public class GlobalGrpcExceptionHandler {

    private static final Metadata.Key<String> ERROR_CODE_KEY =
            Metadata.Key.of("error-code", Metadata.ASCII_STRING_MARSHALLER);
    private static final Metadata.Key<String> ERROR_MESSAGE_KEY =
            Metadata.Key.of("error-message", Metadata.ASCII_STRING_MARSHALLER);

    @GrpcExceptionHandler(UserNotFoundException.class)
    public StatusRuntimeException handleUserNotFound(UserNotFoundException ex) {
        Metadata metadata = new Metadata();
        metadata.put(ERROR_CODE_KEY, "USER_NOT_FOUND");
        metadata.put(ERROR_MESSAGE_KEY, ex.getMessage());
        return Status.NOT_FOUND
                .withDescription(ex.getMessage())
                .asRuntimeException(metadata);
    }

    @GrpcExceptionHandler(InvalidUserException.class)
    public StatusRuntimeException handleInvalidUser(InvalidUserException ex) {
        Metadata metadata = new Metadata();
        metadata.put(ERROR_CODE_KEY, "INVALID_USER");
        metadata.put(ERROR_MESSAGE_KEY, ex.getMessage());
        return Status.INVALID_ARGUMENT
                .withDescription(ex.getMessage())
                .asRuntimeException(metadata);
    }

    @GrpcExceptionHandler(Exception.class)
    public StatusRuntimeException handleGeneric(Exception ex) {
        Metadata metadata = new Metadata();
        metadata.put(ERROR_CODE_KEY, "INTERNAL_ERROR");
        metadata.put(ERROR_MESSAGE_KEY, "Unexpected server error");
        return Status.INTERNAL
                .withDescription("Unexpected server error")
                .withCause(ex)
                .asRuntimeException(metadata);
    }
}
