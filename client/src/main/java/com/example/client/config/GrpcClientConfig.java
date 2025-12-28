package com.example.client.config;

import com.example.common.proto.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class GrpcClientConfig {

    private static final long DEFAULT_DEADLINE_MS = 2000L;

    @GrpcClient("userService")
    private UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub;

    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub() {
        return userServiceBlockingStub;
    }

    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStubWithDeadline() {
        return userServiceBlockingStub.withDeadlineAfter(DEFAULT_DEADLINE_MS, TimeUnit.MILLISECONDS);
    }
}

