package com.example.auth_service.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.auth_service.entity.UserInfo;
import com.example.auth_service.repository.AuthRepo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserInfoService implements UserDetailsService {

    private final AuthRepo repo;

    @Override
    public UserDetails loadUserByUsername(String username) {

        UserInfo user = repo.findByUsername(username);

        if (user == null) {
            log.warn("User not found: {}", username);

            throw new UsernameNotFoundException(
                    "User not found: " + username
            );
        }

        log.info("User fetched successfully: {}", username);

        return User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .build();
    }
}
