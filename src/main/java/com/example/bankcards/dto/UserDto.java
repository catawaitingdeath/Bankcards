package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    @Schema(description = "Id пользователя в формате UUID",
            example = "550e8400-e29b-41d4-a716-446655440000")
    @NotBlank(message = "Поле не может быть пустым")
    private UUID id;

    @Schema(description = "Логин пользователя",
            example = "BiggusDickus")
    @NotBlank(message = "Поле не может быть пустым")
    private String username;

    @Schema(description = "Пароль пользователя",
            example = "MyStr0ngPassw0rd!")
    @NotBlank(message = "Поле не может быть пустым")
    private String password;

    @Schema(description = "Полное имя пользователя",
            example = "Иван Иванов")
    @NotBlank(message = "Поле не может быть пустым")
    private String fullName;

    @Schema(description = "Сет полученных ролей", example = "[\"ADMIN\", \"USER\"]")
    private Set<RoleType> roles;

    @Schema(description = "Активен ли аккаунт",
            example = "True")
    @NotNull(message = "Поле не может быть пустым")
    private boolean enabled;
}
