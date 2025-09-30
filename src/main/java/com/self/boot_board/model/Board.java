package com.self.boot_board.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Board {
    private Long id;
    private String title;
    private String content;
    private Long userId;
    private String username;
    private int viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
