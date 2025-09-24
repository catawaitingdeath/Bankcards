package com.example.bankcards.service;

import com.example.bankcards.dto.JwtRequest;
import com.example.bankcards.dto.JwtResponse;
import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleType;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.AuthUser;
import com.example.bankcards.security.JwtService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

public class AuthServiceTests {
    private AuthService authService;
    private RoleRepository mockRoleRepository;
    private UserRepository mockUserRepository;
    private UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    private JwtService jwtService;
    private PasswordEncoder mockEncoder;
    private AuthenticationManager authenticationManager;

    @BeforeEach
    void setup() {
        mockRoleRepository = mock(RoleRepository.class);
        mockUserRepository = mock(UserRepository.class);
        mockEncoder = mock(BCryptPasswordEncoder.class);
        jwtService = mock(JwtService.class);
        authenticationManager = mock(AuthenticationManager.class);
        authService = new AuthService(mockUserRepository,
                userMapper,
                mockRoleRepository,
                jwtService,
                mockEncoder,
                authenticationManager);
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    void register_Success() {
        var createUser = UserCreateDto.builder()
                .username("new_user")
                .password("password123")
                .fullName("Иван Иванов")
                .build();

        Role roleUser = Role.builder().name(RoleType.USER).build();
        User savedUser = User.builder()
                .id(UUID.randomUUID())
                .username(createUser.getUsername())
                .password("encodedPassword")
                .fullName(createUser.getFullName())
                .roles(Set.of(roleUser))
                .enabled(true)
                .build();

        Mockito.doReturn(false).when(mockUserRepository).existsByUsername(createUser.getUsername());
        Mockito.doReturn(Optional.of(roleUser)).when(mockRoleRepository).findByName(RoleType.USER);
        Mockito.doReturn("encodedPassword").when(mockEncoder).encode(createUser.getPassword());
        Mockito.doReturn(savedUser).when(mockUserRepository).save(Mockito.any(User.class));
        Mockito.doReturn("jwt-token").when(jwtService).generateToken(Mockito.any(AuthUser.class));

        JwtResponse response = authService.register(createUser);

        Assertions.assertThat(response.getToken()).isEqualTo("jwt-token");
        Assertions.assertThat(response.getUser())
                .isNotNull()
                .isEqualTo(userMapper.toDto(savedUser));
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что указанный логин уже существует")
    void register_UsernameTaken() {
        var createUser = UserCreateDto.builder()
                .username("existing_user")
                .password("password123")
                .fullName("Иван Иванов")
                .build();

        Mockito.doReturn(true).when(mockUserRepository).existsByUsername(createUser.getUsername());

        var exception = assertThrows(BadRequestException.class, () -> authService.register(createUser));

        Assertions.assertThat(exception.getMessage()).isEqualTo("Логин занят");
    }

    @Test
    @DisplayName("Успешная аутентификация возвращает JwtResponse")
    void authenticate_Success() {
        JwtRequest request = JwtRequest.builder()
                .password("password123")
                .username("user1")
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .username("user1")
                .password("encodedPassword")
                .fullName("Иван Иванов")
                .enabled(true)
                .build();

        Mockito.doReturn(Optional.of(user)).when(mockUserRepository).findByUsername(user.getUsername());
        Mockito.doReturn("jwt-token").when(jwtService).generateToken(Mockito.any(AuthUser.class));

        JwtResponse response = authService.authenticate(request);

        Assertions.assertThat(response.getToken()).isEqualTo("jwt-token");
        Assertions.assertThat(response.getUser())
                .isNotNull()
                .isEqualTo(userMapper.toDto(user));
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что был передан неверный логин")
    void authenticate_UserNotFound() {
        JwtRequest request = JwtRequest.builder()
                .password("password123")
                .username("user1")
                .build();

        Mockito.when(mockUserRepository.findByUsername("user1")).thenReturn(Optional.empty());

        var exception = assertThrows(BadRequestException.class, () -> authService.authenticate(request));

        Assertions.assertThat(exception.getMessage()).isEqualTo("Неверный логин");
    }
}
