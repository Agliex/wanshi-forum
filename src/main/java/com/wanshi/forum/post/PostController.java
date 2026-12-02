package com.wanshi.forum.post;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import com.wanshi.forum.markdown.MarkdownRenderer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.post.PostDtos.MarkdownRequest;
import static com.wanshi.forum.post.PostDtos.MarkdownResponse;
import static com.wanshi.forum.post.PostDtos.PostCreateRequest;
import static com.wanshi.forum.post.PostDtos.PostDetailDto;
import static com.wanshi.forum.post.PostDtos.PostSummaryDto;
import static com.wanshi.forum.post.PostDtos.PostUpdateRequest;

@RestController
@RequestMapping("/api")
public class PostController {

    private final PostService postService;
    private final MarkdownRenderer markdownRenderer;

    public PostController(PostService postService, MarkdownRenderer markdownRenderer) {
        this.postService = postService;
        this.markdownRenderer = markdownRenderer;
    }

    @GetMapping("/boards/{boardId}/posts")
    public PageResponse<PostSummaryDto> byBoard(@PathVariable Long boardId,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return postService.pageByBoard(boardId, page, size);
    }

    @GetMapping("/posts")
    public PageResponse<PostSummaryDto> latest(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return postService.latest(page, size);
    }

    @GetMapping("/posts/{id}")
    public PostDetailDto detail(@PathVariable Long id) {
        return postService.detail(id);
    }

    @PostMapping("/posts")
    public ResponseEntity<PostDetailDto> create(@Valid @RequestBody PostCreateRequest request,
                                                Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.create(username(authentication), request));
    }

    @PatchMapping("/posts/{id}")
    public PostDetailDto update(@PathVariable Long id,
                                @Valid @RequestBody PostUpdateRequest request,
                                Authentication authentication) {
        return postService.update(id, username(authentication), request);
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        postService.delete(id, username(authentication));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/markdown/preview")
    public MarkdownResponse preview(@Valid @RequestBody MarkdownRequest request) {
        return new MarkdownResponse(markdownRenderer.render(request.contentMd()));
    }

    private String username(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return authentication.getName();
    }
}
