package com.example.client.user;

import com.example.client.config.GrpcClientConfig;
import com.example.common.proto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final GrpcClientConfig grpcClientConfig;

    public UserController(GrpcClientConfig grpcClientConfig) {
        this.grpcClientConfig = grpcClientConfig;
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@RequestBody CreateUserDto dto) {
        CreateUserRequest request = CreateUserRequest.newBuilder()
                .setName(dto.name())
                .setEmail(dto.email())
                .build();

        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();
        UserMessage user = stub.createUser(request);
        return ResponseEntity.ok(toDto(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> get(@PathVariable("id") long id) {
        GetUserRequest request = GetUserRequest.newBuilder().setId(id).build();
        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();
        UserMessage user = stub.getUser(request);
        return ResponseEntity.ok(toDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable("id") long id, @RequestBody UpdateUserDto dto) {
        UpdateUserRequest request = UpdateUserRequest.newBuilder()
                .setId(id)
                .setName(dto.name())
                .setEmail(dto.email())
                .build();

        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();
        UserMessage user = stub.updateUser(request);
        return ResponseEntity.ok(toDto(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        DeleteUserRequest request = DeleteUserRequest.newBuilder().setId(id).build();
        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();
        stub.deleteUser(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> list() {
        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();
        ListUsersResponse response = stub.listUsers(ListUsersRequest.getDefaultInstance());
        List<UserDto> result = response.getUsersList().stream().map(this::toDto).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/paged")
    public ResponseEntity<PagedUsersResponseDto> listPaged(@RequestParam(name = "page", defaultValue = "0") int page,
                                                           @RequestParam(name = "size",defaultValue = "10") int size) {
        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();

        ListUsersPagedRequest request = ListUsersPagedRequest.newBuilder()
                .setPage(page)
                .setSize(size)
                .build();

        ListUsersPagedResponse response = stub.listUsersPaged(request);

        List<UserDto> content = response.getUsersList().stream()
                .map(this::toDto)
                .toList();

        PagedUsersResponseDto body = new PagedUsersResponseDto(
                content,
                response.getPage(),
                response.getSize(),
                response.getTotalElements()
        );

        return ResponseEntity.ok(body);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDto>> search(@RequestParam(name = "q", required = false) String query) {
        UserServiceGrpc.UserServiceBlockingStub stub = grpcClientConfig.userServiceBlockingStubWithDeadline();

        SearchUsersRequest request = SearchUsersRequest.newBuilder()
                .setQuery(query != null ? query : "")
                .build();

        ListUsersResponse response = stub.searchUsers(request);
        List<UserDto> result = response.getUsersList().stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(result);
    }

    private UserDto toDto(UserMessage message) {
        return new UserDto(message.getId(), message.getName(), message.getEmail());
    }
}
