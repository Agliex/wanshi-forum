package com.wanshi.forum.config;

import com.wanshi.forum.board.Board;
import com.wanshi.forum.board.BoardRepository;
import com.wanshi.forum.markdown.MarkdownRenderer;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.reply.Reply;
import com.wanshi.forum.reply.ReplyRepository;
import com.wanshi.forum.reply.ReplyStatus;
import com.wanshi.forum.user.Role;
import com.wanshi.forum.user.User;
import com.wanshi.forum.user.UserRepository;
import com.wanshi.forum.user.UserStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 幂等种子数据：仅在表为空时写入，保证重复启动不重复插入。
 */
@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String DEFAULT_PASSWORD = "demo1234";

    private final UserRepository userRepository;
    private final BoardRepository boardRepository;
    private final PostRepository postRepository;
    private final ReplyRepository replyRepository;
    private final PasswordEncoder passwordEncoder;
    private final MarkdownRenderer markdownRenderer;

    public DataInitializer(UserRepository userRepository, BoardRepository boardRepository,
                           PostRepository postRepository, ReplyRepository replyRepository,
                           PasswordEncoder passwordEncoder, MarkdownRenderer markdownRenderer) {
        this.userRepository = userRepository;
        this.boardRepository = boardRepository;
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
        this.passwordEncoder = passwordEncoder;
        this.markdownRenderer = markdownRenderer;
    }

    @Override
    @Transactional
    public void run(String... args) {
        boolean createdUsers = seedUsers();
        boolean createdBoards = seedBoards();
        boolean createdPosts = seedPosts();
        if (createdUsers || createdBoards || createdPosts) {
            log.info("Seed data initialized: users={}, boards={}, posts={}",
                    userRepository.count(), boardRepository.count(), postRepository.count());
        }
    }

    private boolean seedUsers() {
        if (userRepository.count() > 0) {
            return false;
        }
        createUser("admin", "站长", Role.ADMIN);
        createUser("mod", "版主小李", Role.MODERATOR);
        createUser("alice", "爱丽丝", Role.USER);
        createUser("bob", "鲍勃", Role.USER);
        createUser("carol", "卡罗尔", Role.USER);
        return true;
    }

    private void createUser(String username, String nickname, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setNickname(nickname);
        user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    private boolean seedBoards() {
        if (boardRepository.count() > 0) {
            return false;
        }
        createBoard("课程交流", "course", "课程通知、作业讨论与资料分享", 1);
        createBoard("技术问答", "tech", "编程、框架与工具问题互助", 2);
        createBoard("二手交易", "market", "闲置物品转让与求购", 3);
        createBoard("闲聊灌水", "chat", "轻松话题，注意友善交流", 4);
        return true;
    }

    private void createBoard(String name, String slug, String description, int sortOrder) {
        Board board = new Board();
        board.setName(name);
        board.setSlug(slug);
        board.setDescription(description);
        board.setSortOrder(sortOrder);
        boardRepository.save(board);
    }

    private boolean seedPosts() {
        if (postRepository.count() > 0) {
            return false;
        }
        List<Board> boards = boardRepository.findAllByOrderBySortOrderAsc();
        List<User> users = userRepository.findAll();
        if (boards.isEmpty() || users.isEmpty()) {
            return false;
        }
        String[] titles = {
                "【公告】欢迎来到万事论坛，先看版规",
                "数据库期末复习提纲整理（附例题）",
                "Vue 3 组合式 API 和选项式 API 该怎么选？",
                "求推荐一台 3000 元以内的二手笔记本",
                "Spring Boot 3 升级踩坑记录",
                "这周日的班级读书会还有人参加吗",
                "线性代数作业第 5 题思路讨论",
                "H2 数据库文件锁问题怎么排查",
                "出一张闲置机械键盘（九成新）",
                "大家平时用什么笔记软件",
                "前端路由守卫登录回跳怎么写",
                "关于课程设计选题的一点建议",
                "求购二手显示器 24 寸",
                "Vite 构建速度优化实践",
                "食堂新窗口测评（主观）",
                "Felix 和 Spring Security 6 的整合要点",
                "组队参加黑客马拉松，还差两个人",
                "Markdown 常用语法速查",
                "图书馆占座现象吐槽",
                "期末周自习室推荐"
        };
        String[] contents = {
                "这里是万事论坛。发帖前请先选择对应版块，标题写清楚问题，正文附上必要信息。",
                "整理了三章重点：关系代数、范式、事务隔离级别。文末有 5 道例题。",
                "最近在重构项目，想听听大家的实际体验和踩坑点。",
                "预算有限，主要写代码和看网课，希望续航别太差。",
                "从 2.7 升到 3.x，记录 Security 配置、Jakarta 包名和 Flyway 的变化。",
                "本周日晚上七点，图书馆三楼讨论室，主题是《人月神话》。",
                "第 5 题是不是要先把矩阵化为行阶梯形？我卡在第三步。",
                "启动时报 Database may be already in use，有没有稳妥的解决方式？",
                "青轴，带原包装，价格可小刀，校内自提。",
                "目前在用 Obsidian，但同步有点麻烦，想看看 alternatives。",
                "未登录访问受限页面，登录后怎么回到原地址？",
                "建议选题小一点，能在一个迭代内做完，别贪多。",
                "24 寸 1080p 即可，预算 400 左右。",
                "通过依赖预构建和按需引入，冷启动从 8s 降到 2s。",
                "二楼新开的麻辣香锅窗口，分量足，就是排队久。",
                "无状态 JWT 配置的关键点：关闭 CSRF、设置 SessionCreationPolicy、加过滤器。",
                "48 小时，主题是校园服务，前端后端都需要人。",
                "标题、列表、代码块、引用、链接，够用了。",
                "早上八点去基本没位置，建议错峰。",
                "期末周开放到 23:00，四楼靠窗位置比较安静。"
        };
        Instant base = Instant.now().minus(10, ChronoUnit.DAYS);
        for (int i = 0; i < titles.length; i++) {
            Post post = new Post();
            post.setBoard(boards.get(i % boards.size()));
            post.setAuthor(users.get(i % users.size()));
            post.setTitle(titles[i]);
            post.setContentMd(contents[i]);
            post.setContentHtml(markdownRenderer.render(contents[i]));
            post.setStatus(PostStatus.NORMAL);
            post.setPinned(i == 0);
            post.setFeatured(i == 1 || i == 4);
            post.setViewCount(10L + i * 7L);
            post.setReplyCount(0);
            post.setCreatedAt(base.plus(i * 7L, ChronoUnit.HOURS));
            post.setLastReplyAt(base.plus(i * 7L + 2L, ChronoUnit.HOURS));
            postRepository.save(post);

            int replyCount = i % 4;
            for (int j = 0; j < replyCount; j++) {
                Reply reply = new Reply();
                reply.setPost(post);
                reply.setAuthor(users.get((i + j + 1) % users.size()));
                String content = "回复 " + (j + 1) + "：同意楼上的看法，补充一点细节。";
                reply.setContentMd(content);
                reply.setContentHtml(markdownRenderer.render(content));
                reply.setFloorNo(j + 1);
                reply.setStatus(ReplyStatus.NORMAL);
                reply.setCreatedAt(base.plus(i * 7L + j + 1, ChronoUnit.HOURS));
                replyRepository.save(reply);
            }
            if (replyCount > 0) {
                post.setReplyCount(replyCount);
                post.setLastReplyAt(base.plus(i * 7L + replyCount, ChronoUnit.HOURS));
                postRepository.save(post);
            }
        }
        return true;
    }
}
