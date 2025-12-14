package com.auth.backend.authentication.services;

import com.auth.backend.authentication.dtos.UserDto;


public interface AuthService {

     UserDto registerService(UserDto user);
     void loginService(String email, String password);
}
