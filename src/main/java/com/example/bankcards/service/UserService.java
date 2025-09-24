package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.dto.UserUpdateRolesDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleType;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto getUser(UUID userId) {
        var userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        return userMapper.toDto(userEntity);
    }

    public Page<UserDto> getAllUsers(Integer pageNumber, Integer pageSize) {
        var result = new ArrayList<UserDto>();
        var users = userRepository.findAll(PageRequest.of(pageNumber, pageSize));
        if (users == null) {
            return Page.empty();
        }
        users.forEach(t -> result.add(userMapper.toDto(t)));
        return new PageImpl<>(result, users.getPageable(), users.getTotalElements());
    }

    @Transactional
    public UserDto updateUser(UUID userId, UserCreateDto updateUser) {
        var userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        updateUser.setPassword(passwordEncoder.encode(updateUser.getPassword()));
        userMapper.updateEntity(userEntity, updateUser);
        var result = userRepository.save(userEntity);
        return userMapper.toDto(result);
    }

    @Transactional
    public UserDto updateUserRoles(UUID id, UserUpdateRolesDto rolesDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        Set<Role> roles = rolesDto.getRoles().stream()
                .map(this::getRoleByType)
                .collect(Collectors.toSet());
        if (roles.isEmpty()) {
            throw new BadRequestException("У пользователя должна быть хотя бы одна роль");
        }
        user.setRoles(roles);
        User saved = userRepository.save(user);
        return userMapper.toDto(saved);
    }

    private Role getRoleByType(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseThrow(() -> new BadRequestException("Не найдена роль: " + roleType));
    }

    @Transactional
    public void deleteUser(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        userRepository.deleteById(userId);
    }
}
