package com.wanshi.forum.report;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.reply.Reply;
import com.wanshi.forum.reply.ReplyRepository;
import com.wanshi.forum.reply.ReplyStatus;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.wanshi.forum.report.ReportDtos.ReportCreateRequest;
import static com.wanshi.forum.report.ReportDtos.ReportDto;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final PostRepository postRepository;
    private final ReplyRepository replyRepository;
    private final AuthService authService;

    public ReportService(ReportRepository reportRepository, PostRepository postRepository,
                         ReplyRepository replyRepository, AuthService authService) {
        this.reportRepository = reportRepository;
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
        this.authService = authService;
    }

    @Transactional
    public ReportDto create(String username, ReportCreateRequest request) {
        User reporter = authService.requireActive(username);
        if (request.targetType() == TargetType.POST) {
            Post post = postRepository.findById(request.targetId())
                    .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "举报的帖子不存在"));
            if (post.getStatus() != PostStatus.NORMAL) {
                throw new BizException(ErrorCode.NOT_FOUND, "举报的帖子不存在或已删除");
            }
        } else {
            Reply reply = replyRepository.findById(request.targetId())
                    .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "举报的回复不存在"));
            if (reply.getStatus() != ReplyStatus.NORMAL) {
                throw new BizException(ErrorCode.NOT_FOUND, "举报的回复不存在或已删除");
            }
        }
        Report report = new Report();
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReporter(reporter);
        report.setReason(request.reason());
        report.setDetail(request.detail() == null ? null : request.detail().trim());
        report.setStatus(ReportStatus.PENDING);
        reportRepository.save(report);
        return toDto(report);
    }

    public ReportDto toDto(Report report) {
        String label;
        if (report.getTargetType() == TargetType.POST) {
            label = postRepository.findById(report.getTargetId())
                    .map(Post::getTitle)
                    .orElse("帖子已删除");
        } else {
            label = replyRepository.findById(report.getTargetId())
                    .map(reply -> reply.getPost().getTitle() + " 的回复")
                    .orElse("回复已删除");
        }
        return new ReportDto(
                report.getId(),
                report.getTargetType().name(),
                report.getTargetId(),
                label,
                report.getReporter().getNickname(),
                report.getReason().name(),
                report.getDetail(),
                report.getStatus().name(),
                report.getCreatedAt(),
                report.getHandler() == null ? null : report.getHandler().getNickname(),
                report.getHandledAt());
    }
}
