
package com.example.user_service.service;

import com.example.user_service.Exceptionhandler.UserNotFoundException;
import com.example.user_service.dto.UserDto;
import com.example.user_service.model.Users;
import com.example.user_service.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository repo;

    @InjectMocks
    private UserService service;

    private Users user;
    private UserDto dto;
    private List<UserDto> listDto;

    @BeforeEach
    void init() {
        user = new Users();
        user.setId(1L);
        user.setName("John Doe");
        user.setUserName("john_doe");
        user.setAddress("123 Main Street, London");
        user.setPassword("Josh123@");
        user.setPhoneNumber("9876543210");
        user.setEmailAddress("john.doe@example.com");
        user.setVersion(0L);

        dto = new UserDto();
        dto.setUserId(1L);
        dto.setName("John Doe");
        dto.setAddress("123 Main Street, London");
        dto.setPhoneNumber("9876543210");
        dto.setEmailAddress("john.doe@example.com");

        listDto = new ArrayList<>();
        listDto.add(dto);
    }

    @Test
    void getUserDetailTest() {
        when(repo.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = service.getUserDetail(1L);

        assertEquals(dto.getUserId(), result.getUserId());
        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getAddress(), result.getAddress());
        assertEquals(dto.getEmailAddress(), result.getEmailAddress());
        assertEquals(dto.getPhoneNumber(), result.getPhoneNumber());

        verify(repo).findById(1L);
    }

    @Test
    void getUserDetailNotMatchingIdTest() {
        when(repo.findById(2L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getUserDetail(2L)
        );

        assertEquals("User with Id 2 not found", exception.getMessage());
        verify(repo, never()).save(any(Users.class));
    }

    @Test
    void addUserTest() {
        when(repo.save(user)).thenReturn(user);

        String result = service.addUser(user);

        assertEquals("User Added Successfully", result);
        verify(repo, times(1)).save(user);
    }

    @Test
    void deleteUserTestForCorrectValue() {
        when(repo.findById(1L)).thenReturn(Optional.of(user));

        String result = service.deleteUser(1L);

        assertEquals("User Deleted Successfully", result);
        verify(repo,times(1)).findById(1L);
        verify(repo,times(1)).delete(user);
    }

    @Test
    void deleteUserTestIfUserNotFound() {
        when(repo.findById(2L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.deleteUser(2L)
        );

        assertEquals("User with Id 2 not found", exception.getMessage());
        verify(repo, never()).delete(any(Users.class));
    }

    @Test
    void updateUserDetailTest() {
        Users updatedUser = new Users();
        updatedUser.setId(1L);
        updatedUser.setName("Aditya Jha");
        updatedUser.setAddress("Kolkata, India");
        updatedUser.setEmailAddress("aditya.jha@example.com");
        updatedUser.setPhoneNumber("9123456780");
        updatedUser.setPassword("NewPassword@123");

        when(repo.findById(1L)).thenReturn(Optional.of(user));
        when(repo.save(user)).thenReturn(user);

        String result = service.updateUserDetails(updatedUser);

        assertEquals("User Details Updated Successfully", result);

        assertEquals("Aditya Jha", user.getName());
        assertEquals("Kolkata, India", user.getAddress());
        assertEquals("aditya.jha@example.com", user.getEmailAddress());
        assertEquals("9123456780", user.getPhoneNumber());
        assertEquals("NewPassword@123", user.getPassword());

        verify(repo,times(1)).findById(1L);
        verify(repo,times(1)).save(user);
    }

    @Test
    void updateUserDetailTestIfIncorrectUserId() {
        when(repo.findById(2L)).thenReturn(Optional.empty());

        Users updatedUser = new Users();
        updatedUser.setId(2L);

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.updateUserDetails(updatedUser)
        );

        assertEquals("User with Id 2 not found", exception.getMessage());
        verify(repo, never()).save(any(Users.class));
    }

    @Test
    void getUserDetailsTest() {
        when(repo.findById(1L)).thenReturn(Optional.of(user));

        Users result = service.getUserDetails(1L);

        assertEquals(user, result);
        assertEquals("John Doe", result.getName());
        verify(repo,times(1)).findById(1L);
    }

    @Test
    void getUserDetailsNotFoundTest() {
        when(repo.findById(2L)).thenReturn(Optional.empty());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getUserDetails(2L)
        );

        assertEquals("User with Id 2 not found", exception.getMessage());
    }

    @Test
    void getAllUserTest() {
        when(repo.findAll()).thenReturn(List.of(user));

        List<UserDto> result = service.getAllUser();

        assertEquals(1, result.size());
        assertEquals(dto.getUserId(), result.get(0).getUserId());
        assertEquals(dto.getName(), result.get(0).getName());
        assertEquals(dto.getAddress(), result.get(0).getAddress());
        assertEquals(dto.getEmailAddress(), result.get(0).getEmailAddress());
        assertEquals(dto.getPhoneNumber(), result.get(0).getPhoneNumber());

        verify(repo,times(1)).findAll();
    }

    @Test
    void getAllUserWhenNoUsersExistTest() {
        when(repo.findAll()).thenReturn(List.of());

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.getAllUser()
        );

        assertEquals("No users found", exception.getMessage());
        verify(repo,times(1)).findAll();
    }
}
