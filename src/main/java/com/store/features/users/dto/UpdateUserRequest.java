package com.store.features.users.dto;

public record UpdateUserRequest(
    String name,
    String photoUrl
) {}
