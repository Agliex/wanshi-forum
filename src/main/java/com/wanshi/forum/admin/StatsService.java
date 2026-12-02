package com.wanshi.forum.admin;

import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.post.PostService;
import com.wanshi.forum.reply.ReplyRepository;
import com.wanshi.forum.reply.ReplyStatus;
import com.wanshi.forum.report.ReportRepository;
import com.wanshi.forum.report.ReportStatus;
import com.wanshi.forum.user.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static com.wanshi.forum.admin.AdminDtos.StatsDto;

@Service
public class StatsService {

    private final PostRepository postRepository;
    private final ReplyRepository replyRepository;
    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final PostService postService;

    public StatsService(PostRepository postRepository, ReplyRepository replyRepository,
                        UserRepository userRepository, ReportRepository reportRepository,
                        PostService postService) {
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
        this.userRepository = userRepository;
        this.reportRepository = reportRepository;
        this.postService = postService;
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        var hot = postRepository.findHot(PostStatus.NORMAL, PageRequest.of(0, 5))
                .map(postService::toSummary)
                .getContent();
        return new StatsDto(
                postRepository.countCreatedSince(PostStatus.NORMAL, startOfDay),
                postRepository.countByStatus(PostStatus.NORMAL),
                userRepository.count(),
                replyRepository.countByStatus(ReplyStatus.NORMAL),
                reportRepository.countByStatus(ReportStatus.PENDING),
                hot);
    }
}
