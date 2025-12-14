package com.auth.backend.authentication.controller;

import com.auth.backend.authentication.dtos.UserDto;
import com.auth.backend.authentication.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
//@RequiredArgsConstructor
public class UserController {

    @Autowired
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto){
       UserDto saveUser =  userService.createUser(userDto);
       return ResponseEntity.status(HttpStatus.CREATED).body(saveUser);
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers(){
        return ResponseEntity.ok().body(userService.getAllUsers());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getUserByEmail(@PathVariable String email){
        UserDto user  = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("{id}")
    public ResponseEntity<UserDto>getUserById(@PathVariable String id){
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<String> deleteUserById(@PathVariable String id){
        userService.deleteUser(id);
        return ResponseEntity.ok("User Deleted Successfully!!");
    }

    @PutMapping("{id}")
    public ResponseEntity<UserDto> updateUser(@RequestBody UserDto userDto , @PathVariable String id){
        return ResponseEntity.ok(userService.updateUser(userDto,id));
    }




}
