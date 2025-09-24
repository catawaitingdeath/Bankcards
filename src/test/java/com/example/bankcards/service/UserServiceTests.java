package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

public class UserServiceTests {
    private UserService userService;
    private UserRepository mockUserRepository;
    private RoleRepository mockRoleRepository;
    private UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    private PasswordEncoder mockEncoder;
    private final UUID uuid = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private UserCreateDto userCreateDto1 = UserCreateDto.builder()
            .username("first_user")
            .password("password1")
            .fullName("Иван Иванов")
            .build();
    private UserCreateDto userCreateDto2 = UserCreateDto.builder()
            .username("second_user")
            .password("password2")
            .fullName("Петр Петров")
            .build();

    @BeforeEach
    void setup() {
        mockUserRepository = mock(UserRepository.class);
        mockRoleRepository = mock(RoleRepository.class);
        mockEncoder = mock(BCryptPasswordEncoder.class);
        userService = new UserService(mockUserRepository, userMapper, mockRoleRepository, mockEncoder);
    }

    @Test
    @DisplayName("Возвращает CardDto с переданным id")
    void getUser_Success() {
        var userEntity = userMapper.toEntity(userCreateDto1);
        var userDto = userMapper.toDto(userEntity);

        Mockito.doReturn(Optional.of(userEntity)).when(mockUserRepository).findById(uuid);

        var actual = userService.getUser(uuid);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEqualTo(userDto);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что пользователь с указанным id не найден")
    void getUser_UserNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockUserRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> userService.getUser(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Пользователь не найден");
    }

    @Test
    @DisplayName("Возвращает список всех пользователей в репозитории")
    void getAllUsers_FullRepository() {
        var userEntity1 = userMapper.toEntity(userCreateDto1);
        var userEntity2 = userMapper.toEntity(userCreateDto2);
        var userDto1 = userMapper.toDto(userEntity1);
        var userDto2 = userMapper.toDto(userEntity2);
        List<UserDto> userDtoList = new ArrayList<>();
        userDtoList.add(userDto1);
        userDtoList.add(userDto2);
        List<User> userEntityList = new ArrayList<>();
        userEntityList.add(userEntity1);
        userEntityList.add(userEntity2);
        var pageNumber = 0;
        var pageSize = 10;

        Mockito.doReturn(new PageImpl<>(userEntityList))
                .when(mockUserRepository)
                .findAll(PageRequest.of(pageNumber, pageSize));

        var actual = userService.getAllUsers(pageNumber, pageSize);
        Assertions.assertThat(actual.getContent())
                .isNotNull()
                .containsExactlyInAnyOrderElementsOf(userDtoList);
    }

    @Test
    @DisplayName("Возвращает пустой список")
    void getAllUsers_EmptyRepository() {

        Mockito.doReturn(Page.empty()).when(mockUserRepository)
                .findAll(PageRequest.of(0, 10));

        var actual = userService.getAllUsers(0, 10);
        Assertions.assertThat(actual.getContent()).isEmpty();
    }

    @Test
    @DisplayName("Возвращает обновленный UserDto с переданным id")
    void updateUser_Success() {
        var updateUser = UserCreateDto.builder()
                .username("first_user")
                .password("password1")
                .fullName("Анна Иванова")
                .build();
        var userEntity = userMapper.toEntity(updateUser);
        var userDto = userMapper.toDto(userEntity);

        Mockito.doReturn(Optional.of(userEntity)).when(mockUserRepository).findById(uuid);
        Mockito.doReturn("password1").when(mockEncoder).encode("password1");
        Mockito.doReturn(userEntity).when(mockUserRepository).save(userEntity);

        var actual = userService.updateUser(uuid, updateUser);
        Assertions.assertThat(actual)
                .isNotNull()
                .isEqualTo(userDto);
        Mockito.verify(mockUserRepository).save(userEntity);
        Mockito.verify(mockEncoder).encode("password1");
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что пользователь с указанным id не найден")
    void updateUser_UserNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockUserRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> userService.updateUser(uuid, userCreateDto1));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Пользователь не найден");
    }

    @Test
    @DisplayName("Показывает, что метод удаления пользователя был вызван")
    void deleteUser_Success() {
        var userEntity = new User();
        userEntity.setId(uuid);

        Mockito.doReturn(Optional.of(userEntity)).when(mockUserRepository).findById(uuid);

        userService.deleteUser(uuid);
        Mockito.verify(mockUserRepository, Mockito.times(1)).deleteById(uuid);
    }

    @Test
    @DisplayName("Выбрасывает исключение о том, что пользователь с указанным id не найден")
    void deleteUser_UserNotFound() {

        Mockito.doReturn(Optional.empty()).when(mockUserRepository).findById(uuid);

        var exception = assertThrows(NotFoundException.class, () -> userService.deleteUser(uuid));
        Assertions.assertThat(exception.getMessage())
                .isEqualTo("Пользователь не найден");
    }
}
