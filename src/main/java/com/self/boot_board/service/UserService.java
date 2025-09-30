package com.self.boot_board.service;

import com.self.boot_board.dto.UserDto;
import com.self.boot_board.model.User;
import jakarta.validation.Valid;

import java.util.Optional;

public interface UserService {

    // 회원가입
    UserDto.Response register(@Valid UserDto.RegisterRequest registerRequest);

    Optional<User> login(UserDto.@Valid LoginRequest loginRequest);
}
