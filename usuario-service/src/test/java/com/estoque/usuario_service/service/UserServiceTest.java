package com.estoque.usuario_service.service;

import com.estoque.usuario_service.dto.UserRequestDto;
import com.estoque.usuario_service.dto.UserResponseDto;
import com.estoque.usuario_service.enums.Role;
import com.estoque.usuario_service.exception.InvalidUserOperationException;
import com.estoque.usuario_service.exception.UserAlreadyExistsException;
import com.estoque.usuario_service.mapper.UserMapper;
import com.estoque.usuario_service.model.User;
import com.estoque.usuario_service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        UserRequestDto dto = new UserRequestDto("Admin", "Admin@Estoque.com", "senha1234", Role.ADMIN);
        when(userRepository.existsByEmail("admin@estoque.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userService.create(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldSaveUserWithEncodedPasswordAndNormalizedEmail() {
        UserRequestDto dto = new UserRequestDto("Admin", "  Admin@Estoque.com ", "senha1234", Role.ADMIN);
        User entity = new User();
        UserResponseDto response = new UserResponseDto(
                UUID.randomUUID(), "Admin", "admin@estoque.com", Role.ADMIN, true);

        when(userRepository.existsByEmail("admin@estoque.com")).thenReturn(false);
        when(userMapper.toEntity(dto)).thenReturn(entity);
        when(passwordEncoder.encode("senha1234")).thenReturn("hash-bcrypt");
        when(userRepository.save(entity)).thenReturn(entity);
        when(userMapper.toResponse(entity)).thenReturn(response);

        UserResponseDto result = userService.create(dto);

        assertEquals(response, result);
        assertEquals("admin@estoque.com", entity.getEmail());
        assertEquals("hash-bcrypt", entity.getPassword());
        assertNotEquals("senha1234", entity.getPassword());
    }

    @Test
    void shouldReturnUsersPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        User user = new User();
        UserResponseDto response = new UserResponseDto(
                UUID.randomUUID(), "Admin", "admin@estoque.com", Role.ADMIN, true);

        when(userRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(userMapper.toResponse(user)).thenReturn(response);

        Page<UserResponseDto> result = userService.findAll(pageable);

        assertEquals(List.of(response), result.getContent());
    }

    @Test
    void shouldThrowWhenDeactivatingOwnUser() {
        UUID id = UUID.randomUUID();

        assertThrows(InvalidUserOperationException.class,
                () -> userService.deactivate(id, id));

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldDeactivateUser() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setActive(true);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.deactivate(id, UUID.randomUUID());

        assertFalse(user.isActive());
    }
}
