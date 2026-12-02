package com.wanshi.forum.board;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.wanshi.forum.board.BoardDtos.BoardDto;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @GetMapping
    public List<BoardDto> list() {
        return boardService.listBoards();
    }

    @GetMapping("/{id}")
    public BoardDto detail(@PathVariable Long id) {
        return boardService.getBoard(id);
    }
}
