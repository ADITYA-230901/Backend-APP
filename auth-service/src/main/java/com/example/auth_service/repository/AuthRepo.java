package com.example.auth_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.auth_service.entity.UserInfo;

@Repository
public interface AuthRepo extends JpaRepository<UserInfo,Integer>{
    public UserInfo findByUsername(String username);
}
