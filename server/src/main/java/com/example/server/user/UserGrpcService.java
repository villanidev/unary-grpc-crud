package com.example.server.user;

import com.example.common.proto.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@GrpcService
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserRepository repository;

    public UserGrpcService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void createUser(CreateUserRequest request, StreamObserver<UserMessage> responseObserver) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new InvalidUserException("Name must not be empty");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new InvalidUserException("Email must not be empty");
        }

        UserEntity entity = new UserEntity();
        entity.setName(request.getName());
        entity.setEmail(request.getEmail());

        UserEntity saved = repository.save(entity);

        UserMessage userMessage = toMessage(saved);
        responseObserver.onNext(userMessage);
        responseObserver.onCompleted();
    }

    @Override
    public void getUser(GetUserRequest request, StreamObserver<UserMessage> responseObserver) {
        UserEntity entity = repository.findById(request.getId())
            .orElseThrow(() -> new UserNotFoundException(request.getId()));

        responseObserver.onNext(toMessage(entity));
        responseObserver.onCompleted();
    }

    @Override
    @Transactional
    public void updateUser(UpdateUserRequest request, StreamObserver<UserMessage> responseObserver) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new InvalidUserException("Name must not be empty");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new InvalidUserException("Email must not be empty");
        }

        UserEntity entity = repository.findById(request.getId())
                .orElseThrow(() -> new UserNotFoundException(request.getId()));

        entity.setName(request.getName());
        entity.setEmail(request.getEmail());
        UserEntity saved = repository.save(entity);

        responseObserver.onNext(toMessage(saved));
        responseObserver.onCompleted();
    }

    @Override
    @Transactional
    public void deleteUser(DeleteUserRequest request, StreamObserver<DeleteUserResponse> responseObserver) {
        boolean exists = repository.existsById(request.getId());
        if (!exists) {
            throw new UserNotFoundException(request.getId());
        }

        repository.deleteById(request.getId());
        DeleteUserResponse response = DeleteUserResponse.newBuilder()
                .setDeleted(true)
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void listUsers(ListUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        var users = repository.findAll().stream()
                .map(this::toMessage)
                .collect(Collectors.toList());

        ListUsersResponse response = ListUsersResponse.newBuilder()
                .addAllUsers(users)
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void listUsersPaged(ListUsersPagedRequest request, StreamObserver<ListUsersPagedResponse> responseObserver) {
        int page = request.getPage();
        int size = request.getSize();

        if (page < 0 || size <= 0) {
            throw new InvalidUserException("Page must be >= 0 and size must be > 0");
        }

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<UserEntity> userPage = repository.findAll(pageRequest);

        List<UserMessage> users = userPage.getContent().stream()
                .map(this::toMessage)
                .collect(Collectors.toList());

        ListUsersPagedResponse response = ListUsersPagedResponse.newBuilder()
                .addAllUsers(users)
                .setPage(page)
                .setSize(size)
                .setTotalElements(userPage.getTotalElements())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void searchUsers(SearchUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        String query = request.getQuery();
        List<UserEntity> entities;

        if (query == null || query.isBlank()) {
            entities = repository.findAll();
        } else {
            String q = query.trim();
            entities = repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q);
        }

        List<UserMessage> users = entities.stream()
                .map(this::toMessage)
                .collect(Collectors.toList());

        ListUsersResponse response = ListUsersResponse.newBuilder()
                .addAllUsers(users)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private UserMessage toMessage(UserEntity entity) {
        return UserMessage.newBuilder()
                .setId(entity.getId())
                .setName(entity.getName())
                .setEmail(entity.getEmail())
                .build();
    }
}
