package com.wanshi.forum.board;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.wanshi.forum.board.BoardDtos.BoardDto;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final PostRepository postRepository;

    public BoardService(BoardRepository boardRepository, PostRepository postRepository) {
        this.boardRepository = boardRepository;
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public List<BoardDto> listBoards() {
        return boardRepository.findAllByOrderBySortOrderAsc().stream()
                .map(board -> new BoardDto(board.getId(), board.getName(), board.getSlug(),
                        board.getDescription(), postRepository.countByBoardIdAndStatus(board.getId(), PostStatus.NORMAL)))
                .toList();
    }

    @Transactional(readOnly = true)
    public BoardDto getBoard(Long id) {
        Board board = boardRepository.findById(id).orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "版块不存在"));
        return new BoardDto(board.getId(), board.getName(), board.getSlug(), board.getDescription(),
                postRepository.countByBoardIdAndStatus(board.getId(), PostStatus.NORMAL));
    }

    public Board require(Long id) {
        return boardRepository.findById(id).orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "版块不存在"));
    }
}
