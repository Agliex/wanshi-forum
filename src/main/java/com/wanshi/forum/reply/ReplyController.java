package com.wanshi.forum.reply;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.reply.ReplyDtos.ReplyCreateRequest;
import static com.wanshi.forum.reply.ReplyDtos.ReplyDto;

@RestController
@RequestMapping("/api")
public class ReplyController {

    private final ReplyService replyService;

    public ReplyController(ReplyService replyService) {
        this.replyService = replyService;
    }

    @GetMapping("/posts/{postId}/replies")
    public PageResponse<ReplyDto> page(@PathVariable Long postId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return replyService.page(postId, page, size);
    }

    @PostMapping("/posts/{postId}/replies")
    public ResponseEntity<ReplyDto> create(@PathVariable Long postId,
                                           @Valid @RequestBody ReplyCreateRequest request,
                                           Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(replyService.create(postId, username(authentication), request));
    }

    @DeleteMapping("/replies/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        replyService.delete(id, username(authentication));
        return ResponseEntity.noContent().build();
    }

    private String username(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return authentication.getName();
    }
}
