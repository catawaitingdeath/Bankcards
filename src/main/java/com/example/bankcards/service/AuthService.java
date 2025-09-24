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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public JwtResponse register(UserCreateDto createUser) {
        if (userRepository.existsByUsername(createUser.getUsername())) {
            throw new BadRequestException("Логин занят");
        }
        Role roleUser = roleRepository.findByName(RoleType.USER)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleType.USER).build()));

        User user = User.builder()
                .username(createUser.getUsername())
                .password(passwordEncoder.encode(createUser.getPassword()))
                .fullName(createUser.getFullName())
                .roles(Set.of(roleUser))
                .enabled(true)
                .build();
        User saved = userRepository.save(user);
        AuthUser principal = AuthUser.fromUser(saved);
        String token = jwtService.generateToken(principal);
        return new JwtResponse(token, userMapper.toDto(saved));
    }

    public JwtResponse authenticate(JwtRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Неверный логин"));
        AuthUser authUser = AuthUser.fromUser(user);
        String token = jwtService.generateToken(authUser);
        return new JwtResponse(token, userMapper.toDto(user));
    }
}
