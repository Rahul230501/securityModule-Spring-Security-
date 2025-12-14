package com.auth.backend.authentication.services.Impl;

import com.auth.backend.authentication.dtos.UserDto;
import com.auth.backend.authentication.entities.Provider;
import com.auth.backend.authentication.services.AuthService;
import com.auth.backend.authentication.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private  final UserService userService;
    @Override
    public UserDto registerService(UserDto userdto) {
        userdto.setProvider(Provider.LOCAL);
        return userService.createUser(userdto);
    }

    @Override
    public void loginService(String email, String password) {

    }
}
