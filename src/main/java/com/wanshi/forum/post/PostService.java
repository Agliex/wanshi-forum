package com.wanshi.forum.post;

import com.wanshi.forum.board.Board;
import com.wanshi.forum.board.BoardRepository;
import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import com.wanshi.forum.like.PostLikeRepository;
import com.wanshi.forum.markdown.MarkdownRenderer;
import com.wanshi.forum.tag.Tag;
import com.wanshi.forum.tag.TagRepository;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.Role;
import com.wanshi.forum.user.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.wanshi.forum.post.PostDtos.PostCreateRequest;
import static com.wanshi.forum.post.PostDtos.PostDetailDto;
import static com.wanshi.forum.post.PostDtos.PostSummaryDto;
import static com.wanshi.forum.post.PostDtos.PostUpdateRequest;

@Service
public class PostService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_TAGS = 3;

    private final PostRepository postRepository;
    private final BoardRepository boardRepository;
    private final TagRepository tagRepository;
    private final PostLikeRepository likeRepository;
    private final AuthService authService;
    private final MarkdownRenderer markdownRenderer;

    public PostService(PostRepository postRepository, BoardRepository boardRepository,
                       TagRepository tagRepository, PostLikeRepository likeRepository,
                       AuthService authService, MarkdownRenderer markdownRenderer) {
        this.postRepository = postRepository;
        this.boardRepository = boardRepository;
        this.tagRepository = tagRepository;
        this.likeRepository = likeRepository;
        this.authService = authService;
        this.markdownRenderer = markdownRenderer;
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDto> pageByBoard(Long boardId, int page, int size) {
        if (!boardRepository.existsById(boardId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "版块不存在");
        }
        Pageable pageable = pageable(page, size,
                Sort.by(Sort.Order.desc("pinned"), Sort.Order.desc("lastReplyAt")));
        return PageResponse.of(postRepository.findByBoardIdAndStatus(boardId, PostStatus.NORMAL, pageable),
                this::toSummary);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDto> latest(int page, int size) {
        Pageable pageable = pageable(page, size,
                Sort.by(Sort.Order.desc("pinned"), Sort.Order.desc("createdAt")));
        return PageResponse.of(postRepository.findByStatus(PostStatus.NORMAL, pageable), this::toSummary);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDto> search(String keyword, int page, int size) {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "请输入搜索关键词");
        }
        if (kw.length() > 50) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "搜索关键词不能超过 50 字");
        }
        String escaped = kw.toLowerCase()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        Pageable pageable = pageable(page, size,
                Sort.by(Sort.Order.desc("pinned"), Sort.Order.desc("createdAt")));
        return PageResponse.of(
                postRepository.search(PostStatus.NORMAL, "%" + escaped + "%", pageable),
                this::toSummary);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDto> pageByAuthor(String username, int page, int size) {
        User author = authService.requireByUsername(username);
        Pageable pageable = pageable(page, size, Sort.by(Sort.Order.desc("createdAt")));
        return PageResponse.of(
                postRepository.findByAuthorIdAndStatus(author.getId(), PostStatus.NORMAL, pageable),
                this::toSummary);
    }

    @Transactional
    public PostDetailDto detail(Long id, String username) {
        Post post = requireNormal(id);
        postRepository.increaseViewCount(id);
        post.setViewCount(post.getViewCount() + 1);
        return toDetail(post, username);
    }

    @Transactional
    public PostDetailDto create(String username, PostCreateRequest request) {
        User author = authService.requireActive(username);
        Board board = boardRepository.findById(request.boardId())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "版块不存在"));
        Post post = new Post();
        post.setBoard(board);
        post.setAuthor(author);
        post.setTitle(request.title().trim());
        post.setContentMd(request.contentMd());
        post.setContentHtml(markdownRenderer.render(request.contentMd()));
        post.setTags(resolveTags(request.tags()));
        post.setStatus(PostStatus.NORMAL);
        post.setCreatedAt(Instant.now());
        post.setLastReplyAt(Instant.now());
        postRepository.save(post);
        return toDetail(post, username);
    }

    @Transactional
    public PostDetailDto update(Long id, String username, PostUpdateRequest request) {
        Post post = requireNormal(id);
        User editor = authService.requireActive(username);
        checkAuthorOrAdmin(post, editor);
        post.setTitle(request.title().trim());
        post.setContentMd(request.contentMd());
        post.setContentHtml(markdownRenderer.render(request.contentMd()));
        post.getTags().clear();
        post.getTags().addAll(resolveTags(request.tags()));
        post.setUpdatedAt(Instant.now());
        postRepository.save(post);
        return toDetail(post, username);
    }

    @Transactional
    public void delete(Long id, String username) {
        Post post = requireNormal(id);
        User editor = authService.requireActive(username);
        checkAuthorOrAdmin(post, editor);
        post.setStatus(PostStatus.DELETED);
        post.setUpdatedAt(Instant.now());
        postRepository.save(post);
    }

    @Transactional
    public PostDetailDto setPinned(Long id, String username, boolean pinned) {
        User operator = authService.requireActive(username);
        requireModerator(operator);
        Post post = requireNormal(id);
        post.setPinned(pinned);
        postRepository.save(post);
        return toDetail(post, username);
    }

    @Transactional
    public PostDetailDto setFeatured(Long id, String username, boolean featured) {
        User operator = authService.requireActive(username);
        requireModerator(operator);
        Post post = requireNormal(id);
        post.setFeatured(featured);
        postRepository.save(post);
        return toDetail(post, username);
    }

    public Post requireNormal(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "帖子不存在"));
        if (post.getStatus() != PostStatus.NORMAL) {
            throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在或已删除");
        }
        return post;
    }

    private void checkAuthorOrAdmin(Post post, User user) {
        boolean isAuthor = post.getAuthor().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ADMIN;
        if (!isAuthor && !isAdmin) {
            throw new BizException(ErrorCode.FORBIDDEN, "只能操作自己的帖子");
        }
    }

    private void requireModerator(User user) {
        if (user.getRole() == Role.USER) {
            throw new BizException(ErrorCode.FORBIDDEN, "需要版主或管理员权限");
        }
    }

    private Set<Tag> resolveTags(List<String> names) {
        if (names == null || names.isEmpty()) {
            return new HashSet<>();
        }
        LinkedHashSet<String> cleaned = new LinkedHashSet<>();
        for (String name : names) {
            if (name == null) {
                continue;
            }
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                cleaned.add(trimmed);
            }
        }
        if (cleaned.size() > MAX_TAGS) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "标签最多 3 个");
        }
        Set<Tag> tags = new HashSet<>();
        for (String name : cleaned) {
            if (name.length() > 20) {
                throw new BizException(ErrorCode.VALIDATION_ERROR, "标签不能超过 20 字");
            }
            Tag tag = tagRepository.findByName(name).orElseGet(() -> {
                Tag created = new Tag();
                created.setName(name);
                return tagRepository.save(created);
            });
            tags.add(tag);
        }
        return tags;
    }

    public PostSummaryDto toSummary(Post post) {
        return new PostSummaryDto(
                post.getId(),
                post.getBoard().getId(),
                post.getBoard().getName(),
                post.getTitle(),
                post.getAuthor().getNickname(),
                post.getReplyCount(),
                post.getViewCount(),
                post.getLikeCount(),
                post.isPinned(),
                post.isFeatured(),
                post.getLastReplyAt(),
                post.getCreatedAt());
    }

    private PostDetailDto toDetail(Post post, String username) {
        String html = post.getContentHtml();
        if (html == null || html.isBlank()) {
            html = markdownRenderer.render(post.getContentMd());
        }
        List<String> tagNames = post.getTags().stream()
                .map(Tag::getName)
                .filter(Objects::nonNull)
                .sorted()
                .toList();
        boolean liked = false;
        if (username != null) {
            User viewer = authService.requireByUsername(username);
            liked = likeRepository.existsByPostIdAndUserId(post.getId(), viewer.getId());
        }
        return new PostDetailDto(
                post.getId(),
                post.getBoard().getId(),
                post.getBoard().getName(),
                post.getTitle(),
                post.getContentMd(),
                html,
                post.getAuthor().getNickname(),
                post.getAuthor().getUsername(),
                post.getReplyCount(),
                post.getViewCount(),
                post.getLikeCount(),
                liked,
                post.isPinned(),
                post.isFeatured(),
                tagNames,
                post.getCreatedAt(),
                post.getUpdatedAt());
    }

    private Pageable pageable(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 20 : Math.min(size, MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }
}
