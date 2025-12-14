package com.auth.backend.authentication.services.Impl;

import com.auth.backend.authentication.dtos.UserDto;
import com.auth.backend.authentication.entities.Provider;
import com.auth.backend.authentication.entities.User;
import com.auth.backend.authentication.exception.ResourceNotFoundException;
import com.auth.backend.authentication.helper.UserHelper;
import com.auth.backend.authentication.repositories.UserRepository;
//import jakarta.transaction.Transactional;
import com.auth.backend.authentication.services.UserService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    @Override
    @Transactional
    public UserDto createUser(UserDto userDto) {
        if(userDto==null || userDto.getEmail().isBlank()){
            throw new IllegalArgumentException("Invalid user data");
        }

        if(userRepository.existsByEmail(userDto.getEmail())){
            throw new IllegalArgumentException("User with email "+ userDto.getEmail()+" already exists");
        }

        User user = modelMapper.map(userDto, User.class);
        user.setProvider(userDto.getProvider()!=null ? userDto.getProvider() : Provider.LOCAL);
        userRepository.save(user);

        return modelMapper.map(user, UserDto.class);
    }

    @Override
    public UserDto getUserByEmail(String email) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("Email is not found"));

        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public UserDto getUserById(String userId) {
        UUID uid = UserHelper.parseUUID(userId);
        User user = userRepository.findById(uid).orElseThrow(()->new ResourceNotFoundException("User with this userId not Found!!"));
        return modelMapper.map(user, UserDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user->modelMapper.map(user, UserDto.class)).toList();
    }

    @Override
    public UserDto updateUser(UserDto userDto, String userId) {
        User existingUser =  userRepository
                .findById(UserHelper.parseUUID(userId))
                .orElseThrow(()->new ResourceNotFoundException("User not Found!"));
        if(userDto.getName()!=null)existingUser.setName(userDto.getName());
        if(userDto.getImage()!=null)existingUser.setImage(userDto.getImage());
        if(userDto.getPassword()!=null)existingUser.setPassword(userDto.getPassword());
        if(userDto.getProvider()!=null)existingUser.setProvider(userDto.getProvider());
        existingUser.setEnable(userDto.isEnable());
        existingUser.setUpdatedAt(Instant.now());
        User updateUser = userRepository.save(existingUser);
        return modelMapper.map(updateUser,UserDto.class);
    }

    @Override
    public void deleteUser(String userId) {
     UUID uid  = UserHelper.parseUUID(userId);
     User user = userRepository.findById(uid).orElseThrow(()->new ResourceNotFoundException("User Not Found!!"));
     userRepository.delete(user);
    }
}
