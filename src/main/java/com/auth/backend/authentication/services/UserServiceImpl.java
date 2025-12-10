package com.auth.backend.authentication.services;

import com.auth.backend.authentication.dtos.UserDto;

import java.util.UUID;

public class UserServiceImpl implements UserService{
    @Override
    public UserDto createUser(UserDto userDto) {
        return null;
    }

    @Override
    public UserDto getUserByEmail(String email) {
        return null;
    }

    @Override
    public UserDto getUserById(UUID userId) {
        return null;
    }

    @Override
    public UserDto updateUser(UserDto userDto, UUID userId) {
        return null;
    }

    @Override
    public void deleteUser(UUID userId) {

    }
}
