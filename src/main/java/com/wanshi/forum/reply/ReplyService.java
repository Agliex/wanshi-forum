package com.wanshi.forum.reply;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import com.wanshi.forum.markdown.MarkdownRenderer;
import com.wanshi.forum.notification.NotificationService;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.Role;
import com.wanshi.forum.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.wanshi.forum.reply.ReplyDtos.ReplyCreateRequest;
import static com.wanshi.forum.reply.ReplyDtos.ReplyDto;

@Service
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final PostRepository postRepository;
    private final AuthService authService;
    private final MarkdownRenderer markdownRenderer;
    private final NotificationService notificationService;

    public ReplyService(ReplyRepository replyRepository, PostRepository postRepository,
                        AuthService authService, MarkdownRenderer markdownRenderer,
                        NotificationService notificationService) {
        this.replyRepository = replyRepository;
        this.postRepository = postRepository;
        this.authService = authService;
        this.markdownRenderer = markdownRenderer;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ReplyDto> page(Long postId, int page, int size) {
        requireNormalPost(postId);
        int safeSize = size <= 0 ? 20 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by("floorNo").ascending());
        return PageResponse.of(replyRepository.findByPostIdAndStatus(postId, ReplyStatus.NORMAL, pageable),
                this::toDto);
    }

    @Transactional
    public ReplyDto create(Long postId, String username, ReplyCreateRequest request) {
        User author = authService.requireActive(username);
        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "帖子不存在"));
        if (post.getStatus() != PostStatus.NORMAL) {
            throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在或已删除");
        }
        int floor = post.getReplyCount() + 1;
        Reply reply = new Reply();
        reply.setPost(post);
        reply.setAuthor(author);
        reply.setContentMd(request.contentMd());
        reply.setContentHtml(markdownRenderer.render(request.contentMd()));
        reply.setFloorNo(floor);
        reply.setStatus(ReplyStatus.NORMAL);
        replyRepository.save(reply);

        post.setReplyCount(floor);
        post.setLastReplyAt(Instant.now());
        postRepository.save(post);
        notificationService.notifyReply(post, reply);
        return toDto(reply);
    }

    @Transactional
    public void delete(Long replyId, String username) {
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "回复不存在"));
        if (reply.getStatus() != ReplyStatus.NORMAL) {
            throw new BizException(ErrorCode.NOT_FOUND, "回复不存在或已删除");
        }
        User user = authService.requireActive(username);
        boolean isAuthor = reply.getAuthor().getId().equals(user.getId());
        if (!isAuthor && user.getRole() != Role.ADMIN) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能删除自己的回复");
        }
        reply.setStatus(ReplyStatus.DELETED);
        replyRepository.save(reply);
    }

    private void requireNormalPost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "帖子不存在"));
        if (post.getStatus() != PostStatus.NORMAL) {
            throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在或已删除");
        }
    }

    private ReplyDto toDto(Reply reply) {
        String html = reply.getContentHtml();
        if (html == null || html.isBlank()) {
            html = markdownRenderer.render(reply.getContentMd());
        }
        return new ReplyDto(
                reply.getId(),
                reply.getFloorNo(),
                reply.getAuthor().getNickname(),
                reply.getAuthor().getUsername(),
                html,
                reply.getCreatedAt());
    }
}
