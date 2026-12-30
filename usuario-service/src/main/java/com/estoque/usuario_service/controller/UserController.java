package com.estoque.usuario_service.controller;

import com.estoque.usuario_service.dto.UserRequestDto;
import com.estoque.usuario_service.dto.UserResponseDto;
import com.estoque.usuario_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponseDto> create(
            @Valid @RequestBody UserRequestDto dto){
        UserResponseDto response = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<UserResponseDto>> findAll(
            @PageableDefault(size = 10, sort = "name")Pageable pageable){
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @PatchMapping("/{id}/desactivate")
    public ResponseEntity<UserResponseDto> deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt){
        UUID currentUserId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(userService.deactivate(id, currentUserId));
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<UserResponseDto> reactivate(@PathVariable UUID id){
        return ResponseEntity.ok(userService.reactivate(id));
    }
}
