package com.example.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserDto {
private Long userId;
private String name;
private String address;
private String emailAddress;
private String phoneNumber;
}
