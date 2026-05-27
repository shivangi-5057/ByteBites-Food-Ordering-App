package com.food.user.service;

import com.food.user.dto.LoginRequest;
import com.food.user.dto.LoginResponse;
import com.food.user.dto.UserRequestDTO;
import com.food.user.dto.UserResponseDTO;
import java.util.List;

public interface UserService {

    UserResponseDTO registerUser(UserRequestDTO request);

    UserResponseDTO getUserById(Long id);

    List<UserResponseDTO> getAllUsers();
    
    LoginResponse login(LoginRequest request);

    UserResponseDTO getUserByEmail(String email);
    
    Long getUserIdByEmail(String email);
}
