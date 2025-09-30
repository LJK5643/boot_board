package com.self.boot_board.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

public class UserDto {

    // 회원가입
    @Data
    public static class RegisterRequest {
        @NotBlank(message = "사용자 이름은 필수 항목입니다.")
        @Size(min = 4, max = 20, message = "사용자 이름은 4자 이상 20자 이하이어야 합니다.")
        private String username;

        @NotBlank(message = "비밀번호는 필수 항목입니다.")
        @Size(min = 6, message = "비밀번호는 최소 6자 이상이어야 합니다.")
        private String password;

        @NotBlank(message = "이름은 필수 항목입니다.")
        private String name;

        @NotBlank(message = "이메일은 필수 항목입니다.")
        @Email(message = "유효한 이메일 형식이 아닙니다.")
        private String email;
    }

    @Data
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String username;
        private String name;
        private String email;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "사용자 이름은 필수 항목입니다.")
        private String username;

        @NotBlank(message = "비밀번호는 필수 항목입니다.")
        private String password;
    }
}
