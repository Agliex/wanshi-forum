package com.wanshi.forum.like;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.wanshi.forum.post.PostDtos.LikeResponse;

@Service
public class LikeService {

    private final PostLikeRepository likeRepository;
    private final PostRepository postRepository;
    private final AuthService authService;

    public LikeService(PostLikeRepository likeRepository, PostRepository postRepository,
                       AuthService authService) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.authService = authService;
    }

    @Transactional
    public LikeResponse like(Long postId, String username) {
        User user = authService.requireActive(username);
        Post post = requireNormal(postId);
        if (!likeRepository.existsByPostIdAndUserId(postId, user.getId())) {
            PostLike like = new PostLike();
            like.setPost(post);
            like.setUser(user);
            likeRepository.save(like);
            post.setLikeCount(post.getLikeCount() + 1);
            postRepository.save(post);
        }
        return new LikeResponse(true, post.getLikeCount());
    }

    @Transactional
    public LikeResponse unlike(Long postId, String username) {
        User user = authService.requireActive(username);
        Post post = requireNormal(postId);
        likeRepository.findByPostIdAndUserId(postId, user.getId()).ifPresent(like -> {
            likeRepository.delete(like);
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postRepository.save(post);
        });
        return new LikeResponse(false, post.getLikeCount());
    }

    public boolean isLiked(Long postId, String username) {
        if (username == null) {
            return false;
        }
        return authService.requireByUsername(username).getId() != null
                && likeRepository.existsByPostIdAndUserId(postId, authService.requireByUsername(username).getId());
    }

    private Post requireNormal(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "帖子不存在"));
        if (post.getStatus() != PostStatus.NORMAL) {
            throw new BizException(ErrorCode.NOT_FOUND, "帖子不存在或已删除");
        }
        return post;
    }
}
