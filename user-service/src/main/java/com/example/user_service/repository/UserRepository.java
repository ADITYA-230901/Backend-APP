package com.example.user_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.user_service.model.Users;

public interface UserRepository extends JpaRepository<Users,Long>{
    
}
