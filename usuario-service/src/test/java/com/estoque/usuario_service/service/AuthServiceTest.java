package com.estoque.usuario_service.service;

import com.estoque.usuario_service.dto.LoginRequestDto;
import com.estoque.usuario_service.exception.InvalidCredentialsException;
import com.estoque.usuario_service.model.User;
import com.estoque.usuario_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("admin@estoque.com");
        user.setPassword("hash");
        user.setActive(true);
    }

    @Test
    void shouldThrowWhenPasswordIsWrong() {
        LoginRequestDto dto = new LoginRequestDto("admin@estoque.com", "errada");
        when(userRepository.findByEmail("admin@estoque.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(dto));

        verify(jwtService, never()).generateToken(any());
    }
}
