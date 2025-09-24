package com.example.bankcards.dto;

import com.example.bankcards.entity.RoleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
public class UserUpdateRolesDto {
    @Schema(description = "Роли, присваемые пользователю",
            example = "[\"ADMIN\", \"USER\"]")
    @NotEmpty(message = "Поле не может быть пустым")
    Set<RoleType> roles;
}
