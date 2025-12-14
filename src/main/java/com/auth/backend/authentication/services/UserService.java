package com.auth.backend.authentication.services;

import com.auth.backend.authentication.dtos.UserDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

public interface UserService {

    public UserDto createUser(UserDto userDto);

    public UserDto getUserByEmail(String email);


    UserDto getUserById(String userId);

    public List<UserDto> getAllUsers();

    public UserDto updateUser(UserDto userDto, String userId);



    void deleteUser(String userId);
}
