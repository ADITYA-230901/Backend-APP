
package com.example.user_service.controller;

import com.example.user_service.dto.UserDto;
import com.example.user_service.model.Users;
import com.example.user_service.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService service;

    @Autowired
    private ObjectMapper mapper;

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
    void getUserDetailTest() throws Exception {
        Long userId = 1L;

        Mockito.when(service.getUserDetail(userId))
                .thenReturn(dto);

        mockMvc.perform(
                get("/user/v1/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.name").value(dto.getName()))
                .andExpect(jsonPath("$.address").value(dto.getAddress()))
                .andExpect(jsonPath("$.emailAddress")
                        .value(dto.getEmailAddress()))
                .andExpect(jsonPath("$.phoneNumber")
                        .value(dto.getPhoneNumber()));
    }

    @Test
    public void updateUserDetailTest() throws Exception {

        Mockito.when(service.updateUserDetails(any(Users.class)))
                .thenReturn("User Details Updated Successfully");
        user.setName("Aditya");
        mockMvc.perform(
                put("/user/v1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(content().string("User Details Updated Successfully"));
    }

    @Test 
    public void getUserDetailsTest() throws Exception{
        Long userId=1L;
        Mockito.when(service.getUserDetails(userId)).thenReturn(user);
        mockMvc.perform(
            get("/user/v1/userobj/{id}",userId)
            .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.emailAddress").value(user.getEmailAddress()))
        .andExpect(jsonPath("$.userName").value(user.getUserName()))
        .andExpect(jsonPath("$.phoneNumber").value(user.getPhoneNumber()))
        .andExpect(jsonPath("$.password").value(user.getPassword()));
    }

    @Test 
    public void getAllUserTest() throws Exception{
        Mockito.when(service.getAllUser()).thenReturn(listDto);
        mockMvc.perform(
            get("/user/v1/")
            .contentType(MediaType.APPLICATION_JSON)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value(listDto.get(0).getName()))
        .andExpect(jsonPath("$[0].emailAddress").value(listDto.get(0).getEmailAddress()));
    }

    
@Test
void deleteUserTest() throws Exception {
    Long userId = 1L;
    Mockito.when(service.deleteUser(userId))
            .thenReturn("User Deleted Successfully");

    mockMvc.perform(
            delete("/user/{id}", userId)
                    .accept(MediaType.APPLICATION_JSON)
    )
    .andExpect(status().isOk())
    .andExpect(content().string("User Deleted Successfully"));
}


@Test
void addUserTest() throws Exception {
    Mockito.when(service.addUser(any(Users.class)))
            .thenReturn("User Added Successfully");

    mockMvc.perform(
            post("/user/v1/")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(user))
    )
    .andExpect(status().isCreated())
    .andExpect(content().string("User Added Successfully"));

    Mockito.verify(service, Mockito.times(1))
            .addUser(any(Users.class));
}

}
