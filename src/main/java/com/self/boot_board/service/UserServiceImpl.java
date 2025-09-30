package com.self.boot_board.service;

import com.self.boot_board.dto.UserDto;
import com.self.boot_board.model.User;
import com.self.boot_board.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserDto.Response register(UserDto.RegisterRequest registerRequest) {
        if(userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new IllegalArgumentException("이미 사용 중인 사용자 이름입니다.");
        }

        if(userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        // admin 계정 제한
        if("admin".equalsIgnoreCase(registerRequest.getUsername())) {
            throw new IllegalArgumentException("admin은 사용할 수 없는 사용자 이름입니다.");
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(encodedPassword);
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());

        User savedUser = userRepository.save(user);
        return new UserDto.Response(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getName(),
                savedUser.getEmail()
        );
    }

    @Override
    public Optional<User> login(UserDto.LoginRequest loginRequest) {
        return userRepository.findByUsername(loginRequest.getUsername())
                .filter(user -> {
                    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                    return passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
                });
    }
}
