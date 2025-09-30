package com.self.boot_board.repository;

import com.self.boot_board.model.Board;

import java.util.List;
import java.util.Optional;

public interface BoardRepository {
    List<Board> findAll(int offset, int pageSize);

    int count();

    Board save(Board board);

    Board findById(Long id);

    boolean deleteById(Long id);

    void incrementViewCount(Long id);
}
