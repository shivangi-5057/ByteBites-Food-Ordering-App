package com.food.user.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.food.user.dto.ApiResponse;
import com.food.user.dto.LoginRequest;
import com.food.user.dto.LoginResponse;
import com.food.user.dto.UserRequestDTO;
import com.food.user.dto.UserResponseDTO;
import com.food.user.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ApiResponse<UserResponseDTO> register(
            @Valid @RequestBody UserRequestDTO request) {

        return new ApiResponse<>(
                true,
                "User registered successfully",
                userService.registerUser(request)
        );
    }

    @GetMapping("/me")
    public ApiResponse<UserResponseDTO> getCurrentUser(
            @RequestHeader("X-User-Email") String email) {

        return new ApiResponse<>(
                true,
                "User fetched successfully",
                userService.getUserByEmail(email)
        );
    }

    @GetMapping("/self/id")
    public ApiResponse<Long> getSelfUserId(
            @RequestHeader("X-User-Email") String email) {

        return new ApiResponse<>(
                true,
                "User id fetched successfully",
                userService.getUserIdByEmail(email)
        );
    }

    @GetMapping("/{id:\\d+}")
    public ApiResponse<UserResponseDTO> getUser(@PathVariable Long id) {

        return new ApiResponse<>(
                true,
                "User fetched successfully",
                userService.getUserById(id)
        );
    }
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {

        return new ApiResponse<>(
                true,
                "Login successful",
                userService.login(request)
        );
    }

    @GetMapping("/all")
    public ApiResponse<List<UserResponseDTO>> getAllUsers() {
        return new ApiResponse<>(
                true,
                "Users fetched successfully",
                userService.getAllUsers()
        );
    }
    @GetMapping("/internal/id")
    public Long getUserIdByEmail(@RequestParam String email) {
        return userService.getUserIdByEmail(email);
    }
}