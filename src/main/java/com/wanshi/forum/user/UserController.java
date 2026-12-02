package com.wanshi.forum.user;

import com.wanshi.forum.common.PageResponse;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostService;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.reply.ReplyRepository;
import com.wanshi.forum.reply.ReplyStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.post.PostDtos.PostSummaryDto;
import static com.wanshi.forum.user.ProfileDtos.UserProfileDto;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;
    private final PostRepository postRepository;
    private final ReplyRepository replyRepository;
    private final PostService postService;

    public UserController(AuthService authService, PostRepository postRepository,
                          ReplyRepository replyRepository, PostService postService) {
        this.authService = authService;
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
        this.postService = postService;
    }

    @GetMapping("/{username}")
    public UserProfileDto profile(@PathVariable String username) {
        User user = authService.requireByUsername(username);
        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                postRepository.countByAuthorIdAndStatus(user.getId(), PostStatus.NORMAL),
                replyRepository.countByAuthorIdAndStatus(user.getId(), ReplyStatus.NORMAL),
                user.getCreatedAt());
    }

    @GetMapping("/{username}/posts")
    public PageResponse<PostSummaryDto> posts(@PathVariable String username,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return postService.pageByAuthor(username, page, size);
    }
}
