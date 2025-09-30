package com.self.boot_board.controller;

import com.self.boot_board.dto.BoardDto;
import com.self.boot_board.dto.ResponseDto;
import com.self.boot_board.service.BoardService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/board")
public class BoardController {
    private final BoardService boardService;
    private static final int PAGE_SIZE = 10;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        List<BoardDto.ListResponse> boards = boardService.getBoardList(page, PAGE_SIZE);

        int totalCount = boardService.getTotalBoardCount();

        int totalPages = (int) Math.ceil((double) totalCount / PAGE_SIZE);

        model.addAttribute("boards", boards);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        return "board/list";
    }

    @GetMapping("/write")
    public String writeForm(Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/user/login?redirect=/board/write";
        }

        model.addAttribute("boardRequest", new BoardDto.writeRequest());
        return "board/write";
    }

    @PostMapping("/write")
    public String write(@Valid @ModelAttribute("boardRequest") BoardDto.writeRequest boardRequest,
                        BindingResult bindingResult,
                        HttpSession session,
                        Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/user/login?redirect=/board/write";
        }

        if(bindingResult.hasErrors()) {
            return "board/write";
        }

        try {
            Long boardId = boardService.createBoard(boardRequest, userId);
            return "redirect:/board/view/" + boardId;
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "board/write";
        }
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model, HttpSession session) {
        try {
            BoardDto.DetailResponse board = boardService.getBoardDetail(id);

            model.addAttribute("board", board);
            model.addAttribute("currentUserId", session.getAttribute("userId"));

            return "board/view";
        } catch (IllegalArgumentException e) {
            return "redirect:/board/list";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/user/login?redirect=/board/edit/" + id;
        }

        try {
            BoardDto.DetailResponse board = boardService.getBoardDetail(id);

            if (!board.getUserId().equals(userId)) {
                return "redirect:/board/view/" + id;
            }

            BoardDto.writeRequest request = new BoardDto.writeRequest();
            request.setTitle(board.getTitle());
            request.setContent(board.getContent());

            model.addAttribute("boardId", id);
            model.addAttribute("boardRequest", request);

            return "board/edit";
        } catch (IllegalArgumentException e) {
            return "redirect:/board/list";
        }
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("boardRequest") BoardDto.writeRequest request,
                       BindingResult bindingResult,
                       HttpSession session,
                       Model model) {
        // 로그인 여부 확인
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/user/login?redirect=/board/edit/" + id;
        }

        // 유효성 검사 실패 시 수정 페이지로 다시 이동
        if (bindingResult.hasErrors()) {
            model.addAttribute("boardId", id);
            return "board/edit";
        }

        try {
            // 게시글 수정
            boardService.updateBoard(id, request, userId);
            return "redirect:/board/view/" + id;
        } catch (IllegalArgumentException e) {
            model.addAttribute("boardId", id);
            model.addAttribute("errorMessage", e.getMessage());
            return "board/edit";
        }
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/user/login";
        }

        try {
            boardService.deleteBoard(id, userId);
            return "redirect:/board/list";
        } catch (IllegalArgumentException e) {
            return "redirect:/board/view/" + id;
        }
    }

    // REST API
    @PostMapping("/api/list")
    @ResponseBody
    public ResponseDto<List<BoardDto.ListResponse>> listApi(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        List<BoardDto.ListResponse> boards = boardService.getBoardList(page, size);
        return ResponseDto.success("게시글 목록 조회 성공", boards);
    }

    @PostMapping("/api/view/{id}")
    @ResponseBody
    public ResponseDto<BoardDto.DetailResponse> viewApi(@PathVariable Long id) {
        try {
            BoardDto.DetailResponse board = boardService.getBoardDetail(id);
            return ResponseDto.success("게시글 조회 성공", board);
        } catch (IllegalArgumentException e) {
            return ResponseDto.fail(e.getMessage());
        }
    }

    @PostMapping("/api/write")
    @ResponseBody
    public ResponseDto<Long> writeApi(@Valid @RequestBody BoardDto.writeRequest request, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if(userId == null) {
            return ResponseDto.fail("로그인이 필요한 서비스입니다.");
        }
        try{
            Long boardId = boardService.createBoard(request, userId);
            return ResponseDto.success("게시글 등록 성공", boardId);
        } catch (IllegalArgumentException e) {
            return ResponseDto.fail(e.getMessage());
        }
    }

    @PostMapping("/api/edit/{id}")
    @ResponseBody
    public ResponseDto<BoardDto.DetailResponse> editApi(@PathVariable Long id,
                                                        @Valid @RequestBody BoardDto.writeRequest request,
                                                        HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseDto.fail("로그인이 필요합니다.");
        }

        try {
            BoardDto.DetailResponse board = boardService.updateBoard(id, request, userId);
            return ResponseDto.success("게시글 수정 성공", board);
        } catch (IllegalArgumentException e) {
            return ResponseDto.fail(e.getMessage());
        }
    }

    @DeleteMapping("/api/delete/{id}")
    @ResponseBody
    public ResponseDto<Boolean> deleteApi(
            @PathVariable Long id,
            HttpSession session) {

        // 로그인 여부 확인
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseDto.fail("로그인이 필요합니다.");
        }

        try {
            boolean result = boardService.deleteBoard(id, userId);
            return ResponseDto.success("게시글 삭제 성공", result);
        } catch (IllegalArgumentException e) {
            return ResponseDto.fail(e.getMessage());
        }
    }

}
