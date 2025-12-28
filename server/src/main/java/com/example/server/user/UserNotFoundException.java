package com.example.server.user;

public class UserNotFoundException extends RuntimeException {

    private final long userId;

    public UserNotFoundException(long userId) {
        super("User with id=" + userId + " not found");
        this.userId = userId;
    }

    public long getUserId() {
        return userId;
    }
}
