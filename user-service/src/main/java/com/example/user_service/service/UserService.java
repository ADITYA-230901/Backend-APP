package com.example.user_service.service;


import java.util.ArrayList;
import java.util.List;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.user_service.dto.UserDto;
// import com.example.user.DTO.UserPasswordUpdate;
import com.example.user_service.Exceptionhandler.UserNotFoundException;
import com.example.user_service.model.Users;
import com.example.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

    private final UserRepository repo;
    UserService (UserRepository repository){
        this.repo=repository;
    }
    


    public UserDto getUserDetail(Long userId) {
        Users user = repo.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User with Id " + userId + " not found"));

        log.debug("User found. userId={}", userId);

        return new UserDto(
                user.getId(),
                user.getName(),
                user.getAddress(),
                user.getEmailAddress(),
            user.getPhoneNumber());
    }

  
    public String addUser(Users user) {
        log.info("Creating user with email={}", user.getEmailAddress());
        // BCryptPasswordEncoder en=new BCryptPasswordEncoder();
        // user.setPassword(en.encode(user.getPassword()));
        Users savedUser = repo.save(user);
        log.info("User created successfully. userId={}", savedUser.getId());
        return "User Added Successfully";
    }

 
    public String deleteUser(Long id) {
        Users user = repo.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User with Id " + id + " not found"));
        repo.delete(user);
        log.info("User deleted successfully. userId={}", id);
        return "User Deleted Successfully";
    }

    @Transactional
    public String updateUserDetails(Users newUser) {
        Users user = repo.findById(newUser.getId())
                .orElseThrow(() ->
                        new UserNotFoundException("User with Id " + newUser.getId() + " not found"));
        user.setName(newUser.getName());
        user.setAddress(newUser.getAddress());
        user.setEmailAddress(newUser.getEmailAddress());
        user.setPhoneNumber(newUser.getPhoneNumber());
        user.setPassword(newUser.getPassword());
        repo.save(user);
        log.info("User updated successfully. userId={}", user.getId());
        return "User Details Updated Successfully";
    }

    // @Transactional
    // public String updatePassword(UserPasswordUpdate obj) {
    //     BCryptPasswordEncoder en=new BCryptPasswordEncoder();
    //     User user = repo.findById(obj.getId())
    //             .orElseThrow(() ->
    //                     new UserNotFoundException("User with Id " + obj.getId() + " not found"));
    //     if (!user.getEmailAddress().equals(obj.getEmail())
    //             || !(en.matches(obj.getOldpass(),user.getPassword()))) {
    //         throw new GenericException("Invalid email or password");
    //     }
    //     user.setPassword(en.encode(obj.getNewpass()));
    //     repo.save(user);
    //     log.info("Password updated successfully. userId={}", obj.getId());
    //     return "Password Updated Successfully";
    // }

  
    public Users getUserDetails(Long id) {
        log.debug("Fetching user entity. userId={}", id);
        return repo.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User with Id " + id + " not found"));
    }


    public List<UserDto> getAllUser() {
        log.info("Fetching all users");
        List<Users> users = repo.findAll();
        if (users.isEmpty()) {
            throw new UserNotFoundException("No users found");
        }
        List<UserDto> dtoList = new ArrayList<>();
        for (Users user : users) {
            dtoList.add(new UserDto(
                    user.getId(),
                    user.getName(),
                    user.getAddress(),
                    user.getEmailAddress(),
                user.getPhoneNumber()));
        }
        log.info("Fetched {} users", dtoList.size());
        return dtoList;
    }
}
