package com.auth.backend.authentication.services;

import com.auth.backend.authentication.dtos.UserDto;

import java.util.UUID;

public interface UserService {

    public UserDto createUser(UserDto userDto);

    public UserDto getUserByEmail(String email);

    public UserDto getUserById(UUID userId);

    public UserDto updateUser(UserDto userDto, UUID userId);

    public void deleteUser(UUID userId);



}
