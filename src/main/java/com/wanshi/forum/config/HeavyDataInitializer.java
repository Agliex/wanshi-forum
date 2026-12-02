package com.wanshi.forum.config;

import com.wanshi.forum.board.Board;
import com.wanshi.forum.board.BoardRepository;
import com.wanshi.forum.markdown.MarkdownRenderer;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.user.User;
import com.wanshi.forum.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * 压力种子：仅在 demo-heavy profile 下生成 1000 帖，用于验证分页与搜索性能。
 * 启动方式：--spring.profiles.active=demo,demo-heavy
 */
@Component
@Profile("demo-heavy")
@Order(2)
public class HeavyDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(HeavyDataInitializer.class);
    private static final int TARGET_POSTS = 1020;

    private final PostRepository postRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final MarkdownRenderer markdownRenderer;

    public HeavyDataInitializer(PostRepository postRepository, BoardRepository boardRepository,
                                UserRepository userRepository, MarkdownRenderer markdownRenderer) {
        this.postRepository = postRepository;
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
        this.markdownRenderer = markdownRenderer;
    }

    @Override
    @Transactional
    public void run(String... args) {
        long existing = postRepository.count();
        if (existing >= TARGET_POSTS) {
            return;
        }
        List<Board> boards = boardRepository.findAllByOrderBySortOrderAsc();
        List<User> users = userRepository.findAll();
        if (boards.isEmpty() || users.isEmpty()) {
            return;
        }
        int toCreate = (int) (TARGET_POSTS - existing);
        Instant base = Instant.now().minus(60, ChronoUnit.DAYS);
        List<Post> batch = new ArrayList<>(100);
        for (int i = 0; i < toCreate; i++) {
            Post post = new Post();
            post.setBoard(boards.get(i % boards.size()));
            post.setAuthor(users.get(i % users.size()));
            post.setTitle("压力测试帖子 #" + (i + 1) + "：1000 帖性能验证");
            String content = "这是第 " + (i + 1) + " 条压力测试数据，用于验证 1000 帖场景下的分页、搜索与详情性能。";
            post.setContentMd(content);
            post.setContentHtml(markdownRenderer.render(content));
            post.setStatus(PostStatus.NORMAL);
            post.setViewCount(i % 50);
            post.setCreatedAt(base.plus(i, ChronoUnit.MINUTES));
            post.setLastReplyAt(post.getCreatedAt());
            batch.add(post);
            if (batch.size() == 100) {
                postRepository.saveAll(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            postRepository.saveAll(batch);
        }
        log.info("Heavy seed completed: posts={}", postRepository.count());
    }
}
