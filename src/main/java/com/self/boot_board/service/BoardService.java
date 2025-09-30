package com.self.boot_board.service;

import com.self.boot_board.dto.BoardDto;
import jakarta.validation.Valid;

import java.util.List;

public interface BoardService {
    List<BoardDto.ListResponse> getBoardList(int page, int pageSize);

    int getTotalBoardCount();

    Long createBoard(BoardDto.@Valid writeRequest boardRequest, Long userId);

    BoardDto.DetailResponse getBoardDetail(Long id);

    BoardDto.DetailResponse updateBoard(Long id, BoardDto.@Valid writeRequest request, Long userId);

    boolean deleteBoard(Long id, Long userId);
}
