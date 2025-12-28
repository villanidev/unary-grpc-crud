package com.example.client.user;

import java.util.List;

public record PagedUsersResponseDto(List<UserDto> content, int page, int size, long totalElements) {
}
