package com.self.boot_board.service;

import com.self.boot_board.dto.BoardDto;
import com.self.boot_board.model.Board;
import com.self.boot_board.repository.BoardRepository;
import com.self.boot_board.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BoardServiceImpl implements BoardService {
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    public BoardServiceImpl(BoardRepository boardRepository, UserRepository userRepository) {
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<BoardDto.ListResponse> getBoardList(int page, int pageSize) {
        int offset = page * pageSize;

        List<Board> boards = boardRepository.findAll(offset, pageSize);

        return boards.stream().map(board -> new BoardDto.ListResponse(
                board.getId(),
                board.getTitle(),
                board.getUsername(),
                board.getViewCount(),
                board.getCreatedAt()
        )).toList();
    }

    @Override
    public int getTotalBoardCount() {
        return boardRepository.count();
    }

    @Override
    @Transactional
    public Long createBoard(BoardDto.@Valid writeRequest boardRequest, Long userId) {
        Board board = new Board();
        board.setTitle(boardRequest.getTitle());
        board.setContent(boardRequest.getContent());
        board.setUserId(userId);
        Board saveboard = boardRepository.save(board);
        return saveboard.getId();
    }

    @Override
    public BoardDto.DetailResponse getBoardDetail(Long id) {
        Board board = boardRepository.findById(id);

        boardRepository.incrementViewCount(id);
        board.setViewCount(board.getViewCount() + 1);

        return new BoardDto.DetailResponse(
                board.getId(),
                board.getTitle(),
                board.getContent(),
                board.getUsername(),
                board.getUserId(),
                board.getViewCount(),
                board.getCreatedAt(),
                board.getUpdatedAt()
        );
    }

    @Override
    @Transactional
    public BoardDto.DetailResponse updateBoard(Long id, BoardDto.@Valid writeRequest request, Long userId) {
        Board board = boardRepository.findById(id);
        board.setTitle(request.getTitle());
        board.setContent(request.getContent());

        Board updateBoard = boardRepository.save(board);
        return new BoardDto.DetailResponse(
                board.getId(),
                board.getTitle(),
                board.getContent(),
                board.getUsername(),
                board.getUserId(),
                board.getViewCount(),
                board.getCreatedAt(),
                board.getUpdatedAt()
        );
    }

    @Override
    @Transactional
    public boolean deleteBoard(Long id, Long userId) {
        Board board = boardRepository.findById(id);

        return boardRepository.deleteById(id);
    }
}
