package com.example.user_service.controller;

import com.example.user_service.model.Users;
import com.example.user_service.service.UserService;
import com.example.user_service.dto.UserDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    private final UserService service;

    UserController (UserService service){
        this.service=service;
    }

    @GetMapping("/v1/{userId}")
    public ResponseEntity<UserDto> getUserDetail(
            @PathVariable @Positive Long userId) {
        UserDto dto = service.getUserDetail(userId);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/v1/")
    public ResponseEntity<String> updateUserDetails(
            @Valid @RequestBody Users newUser) {
        String message = service.updateUserDetails(newUser);
        return ResponseEntity.ok(message);
    }

 
    // @PutMapping("/v1/password/")
    // public ResponseEntity<String> updatePassword(
    //         @Valid @RequestBody UserPasswordUpdate obj) {
    //     String message = service.updatePassword(obj);
    //     return ResponseEntity.ok(message);
    // }

  
    @GetMapping("/v1/userobj/{id}")
    public ResponseEntity<Users> getUserDetails(
            @PathVariable @Positive Long id) {
        Users user = service.getUserDetails(id);
        return ResponseEntity.ok(user);
    }


    @GetMapping("/v1/")
    public ResponseEntity<List<UserDto>> getAllUser() {
        List<UserDto> users = service.getAllUser();
        return ResponseEntity.ok(users);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable @Positive Long id) {
        String message = service.deleteUser(id);
        return ResponseEntity.ok(message);
    }

    @PostMapping("/v1/")
    public ResponseEntity<String> addUser(
            @Valid @RequestBody Users user) {
        String message = service.addUser(user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(message);
    }
}
