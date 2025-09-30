package com.self.boot_board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

public class BoardDto {

    @Data
    public static class writeRequest {
        @NotBlank(message = "제목은 필수 입력 항목입니다.")
        @Size(max = 100, message = "제목은 최대 100자까지 입력 가능합니다.")
        private String title;

        @NotBlank(message = "내용은 필수 입력 항목입니다.")
        private String content;
    }

    @Data
    @AllArgsConstructor
    public static class ListResponse {
        private Long id;
        private String title;
        private String username;
        private int viewCount;
        private LocalDateTime createdAt;
    }

    @Data
    @AllArgsConstructor
    public static class DetailResponse {
        private Long id;
        private String title;
        private String content;
        private String username;
        private Long userId;
        private int viewCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
