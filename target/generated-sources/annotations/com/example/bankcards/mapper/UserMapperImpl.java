package com.example.bankcards.mapper;

import com.example.bankcards.dto.UserCreateDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-24T20:23:30+0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.7 (Microsoft)"
)
@Component
public class UserMapperImpl extends UserMapper {

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto.UserDtoBuilder userDto = UserDto.builder();

        userDto.id( user.getId() );
        userDto.username( user.getUsername() );
        userDto.password( user.getPassword() );
        userDto.fullName( user.getFullName() );
        userDto.roles( mapRoles( user.getRoles() ) );
        userDto.enabled( user.isEnabled() );

        return userDto.build();
    }

    @Override
    public User toEntity(UserCreateDto userCreateDto) {
        if ( userCreateDto == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.username( userCreateDto.getUsername() );
        user.password( userCreateDto.getPassword() );
        user.fullName( userCreateDto.getFullName() );

        return user.build();
    }

    @Override
    public void updateEntity(User entity, UserCreateDto dto) {
        if ( dto == null ) {
            return;
        }

        entity.setUsername( dto.getUsername() );
        entity.setPassword( dto.getPassword() );
        entity.setFullName( dto.getFullName() );
    }
}
