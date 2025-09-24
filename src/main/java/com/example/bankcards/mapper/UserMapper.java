package com.example.bankcards.mapper;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleType;
import com.example.bankcards.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.Set;
import java.util.stream.Collectors;

import static org.mapstruct.ReportingPolicy.IGNORE;

@Mapper(componentModel = "spring", unmappedTargetPolicy = IGNORE)
public abstract class UserMapper {

    public abstract UserDto toDto(User user);

    Set<RoleType> mapRoles(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(Role::getName) // предполагается, что Role имеет поле RoleType name
                .collect(Collectors.toSet());
    }

    public abstract User toEntity(UserCreateDto userCreateDto);

    public abstract void updateEntity(@MappingTarget User entity, UserCreateDto dto);
}
