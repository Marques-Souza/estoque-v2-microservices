package com.estoque.usuario_service.service;


import com.estoque.usuario_service.dto.UserRequestDto;
import com.estoque.usuario_service.dto.UserResponseDto;
import com.estoque.usuario_service.exception.InvalidUserOperationException;
import com.estoque.usuario_service.exception.UserAlreadyExistsException;
import com.estoque.usuario_service.exception.UserNotFoundException;
import com.estoque.usuario_service.mapper.UserMapper;
import com.estoque.usuario_service.model.User;
import com.estoque.usuario_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto create(UserRequestDto dto){
        String email = dto.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)){
            throw new UserAlreadyExistsException("Email already registered.");
        }

        User user = userMapper.toEntity(dto);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.password()));

        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDto> findAll(Pageable pageable){
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional
    public UserResponseDto deactivate(UUID id, UUID currentUserId){
        if (id.equals(currentUserId)){
            throw new InvalidUserOperationException("You cannot deactivate your own user.");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found."));
        user.setActive(false);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponseDto reactivate(UUID id){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException("User not found."));
        user.setActive(true);
        return userMapper.toResponse(userRepository.save(user));
    }
}
