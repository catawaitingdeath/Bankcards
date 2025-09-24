package com.example.bankcards.controller;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserUpdateRolesDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleType;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Set;

public class UserControllerTests extends BasicControllerTests{

    @Autowired
    private ObjectMapper objectMapper;
    private User user;
    @Autowired private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .username("user")
                .fullName("Иван Иванов")
                .password("password")
                .enabled(true)
                .roles(Set.of(roleRepository.findByName(RoleType.USER).get()))
                .build();
        userRepository.save(user);
    }

    @Test
    void getUserTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/users/{id}", user.getId()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("user"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.fullName").value("Иван Иванов"));
    }

    @Test
    void getAllUsersTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content[0].username").value("user"));
    }

    @Test
    void updateUserTest() throws Exception {
        UserCreateDto updatedDto = new UserCreateDto();
        updatedDto.setUsername("updatedUser");
        updatedDto.setFullName("Иван Петров");
        updatedDto.setPassword("newPassword");

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/users/{id}", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.username").value("updatedUser"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.fullName").value("Иван Петров"));
    }

    @Test
    void updateRolesTest() throws Exception {
        UserUpdateRolesDto rolesDto = new UserUpdateRolesDto();
        rolesDto.setRoles(Set.of(RoleType.USER));

        mockMvc.perform(MockMvcRequestBuilders.patch("/api/users/{id}/roles", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rolesDto)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.roles[0]").value("USER"));
    }

    @Test
    void deleteUserTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/{id}", user.getId()))
                .andExpect(MockMvcResultMatchers.status().isNoContent());

        Assertions.assertThat(userRepository.findById(user.getId())).isEmpty();
    }
}
