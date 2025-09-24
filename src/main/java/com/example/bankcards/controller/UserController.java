package com.example.bankcards.controller;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.dto.UserUpdateRolesDto;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    @Operation(summary = "Получение информации о пользователе")
    public UserDto getUser(
            @Parameter(in = ParameterIn.PATH, description = "Id пользователя")
            @PathVariable UUID id
    ) {
        return userService.getUser(id);
    }

    @GetMapping
    @Operation(summary = "Получение списка всех пользователей")
    public Page<UserDto> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return userService.getAllUsers(page, size);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Обновление информации о пользователе")
    public UserDto updateCard(
            @Parameter(in = ParameterIn.PATH, description = "Id пользователя")
            @PathVariable UUID id,
            @RequestBody @Valid UserCreateDto updatedUser
    ) {
        return userService.updateUser(id, updatedUser);
    }

    @PatchMapping("/{id}/roles")
    @Operation(summary = "Обновление ролей пользователя")
    public UserDto updateRoles(
            @Parameter(in = ParameterIn.PATH, description = "Id пользователя")
            @PathVariable UUID id,
            @RequestBody @Valid UserUpdateRolesDto rolesDto
    ) {
        return userService.updateUserRoles(id, rolesDto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удаление пользователя")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @Parameter(in = ParameterIn.PATH, description = "Id пользователя")
            @PathVariable UUID id
    ) {
        userService.deleteUser(id);
    }
}
