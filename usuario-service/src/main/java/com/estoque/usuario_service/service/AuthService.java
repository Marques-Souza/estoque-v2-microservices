package com.estoque.usuario_service.service;

import com.estoque.usuario_service.dto.LoginRequestDto;
import com.estoque.usuario_service.dto.LoginResponseDto;
import com.estoque.usuario_service.exception.InvalidCredentialsException;
import com.estoque.usuario_service.model.User;
import com.estoque.usuario_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponseDto login(LoginRequestDto dto){
        String email = dto.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new InvalidCredentialsException("Invalid email or password."));

        if (!user.isActive() || !passwordEncoder.matches(dto.password(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        return new LoginResponseDto(jwtService.generateToken(user), "Bearer");
    }
}
