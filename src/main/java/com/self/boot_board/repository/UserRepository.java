package com.self.boot_board.repository;

import com.self.boot_board.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.awt.image.BufferedImageOp;
import java.util.Optional;

public interface UserRepository {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    User save(User user);

    Optional<User> findByUsername(String username);
}
