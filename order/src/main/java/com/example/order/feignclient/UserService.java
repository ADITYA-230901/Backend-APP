package com.example.order.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.order.Dto.UserDto;

import jakarta.validation.constraints.Positive;

@FeignClient(name = "user-service", url = "http://localhost:8080/user")
public interface UserService {
    @GetMapping("/v1/{userId}")
    public ResponseEntity<UserDto> getUserDetail(
            @PathVariable @Positive Long userId);
}
