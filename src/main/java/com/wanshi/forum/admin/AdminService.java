package com.wanshi.forum.admin;

import com.wanshi.forum.board.Board;
import com.wanshi.forum.board.BoardRepository;
import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import com.wanshi.forum.post.PostRepository;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.report.Report;
import com.wanshi.forum.report.ReportRepository;
import com.wanshi.forum.report.ReportService;
import com.wanshi.forum.report.ReportStatus;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.Role;
import com.wanshi.forum.user.User;
import com.wanshi.forum.user.UserRepository;
import com.wanshi.forum.user.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.wanshi.forum.admin.AdminDtos.AdminUserDto;
import static com.wanshi.forum.admin.AdminDtos.BoardRequest;
import static com.wanshi.forum.report.ReportDtos.ReportDto;

@Service
public class AdminService {

    private final ReportRepository reportRepository;
    private final ReportService reportService;
    private final PostRepository postRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    public AdminService(ReportRepository reportRepository, ReportService reportService,
                        PostRepository postRepository, BoardRepository boardRepository,
                        UserRepository userRepository, AuthService authService) {
        this.reportRepository = reportRepository;
        this.reportService = reportService;
        this.postRepository = postRepository;
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportDto> reports(String status, int page, int size, String adminUsername) {
        authService.requireAdmin(adminUsername);
        int safeSize = size <= 0 ? 20 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);
        Page<Report> result;
        if (status == null || status.isBlank()) {
            result = reportRepository.findAllByOrderByCreatedAtDesc(pageable);
        } else {
            result = reportRepository.findByStatusOrderByCreatedAtDesc(parseStatus(status), pageable);
        }
        return PageResponse.of(result, reportService::toDto);
    }

    @Transactional
    public ReportDto handle(Long id, String status, String adminUsername) {
        User admin = authService.requireAdmin(adminUsername);
        ReportStatus target = parseStatus(status);
        if (target == ReportStatus.PENDING) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "处理结果只能是 RESOLVED 或 REJECTED");
        }
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "举报不存在"));
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "该举报已处理");
        }
        report.setStatus(target);
        report.setHandler(admin);
        report.setHandledAt(Instant.now());
        reportRepository.save(report);
        return reportService.toDto(report);
    }

    @Transactional
    public Board createBoard(String adminUsername, BoardRequest request) {
        authService.requireAdmin(adminUsername);
        if (boardRepository.existsByName(request.name().trim())) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "版块名称已存在");
        }
        if (boardRepository.existsBySlug(request.slug().trim())) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "版块标识已存在");
        }
        Board board = new Board();
        board.setName(request.name().trim());
        board.setSlug(request.slug().trim());
        board.setDescription(request.description());
        board.setSortOrder(request.sortOrder());
        return boardRepository.save(board);
    }

    @Transactional
    public Board updateBoard(Long id, String adminUsername, BoardRequest request) {
        authService.requireAdmin(adminUsername);
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "版块不存在"));
        String name = request.name().trim();
        String slug = request.slug().trim();
        if (!name.equals(board.getName()) && boardRepository.existsByName(name)) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "版块名称已存在");
        }
        if (!slug.equals(board.getSlug()) && boardRepository.existsBySlug(slug)) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "版块标识已存在");
        }
        board.setName(name);
        board.setSlug(slug);
        board.setDescription(request.description());
        board.setSortOrder(request.sortOrder());
        return boardRepository.save(board);
    }

    @Transactional
    public void deleteBoard(Long id, String adminUsername) {
        authService.requireAdmin(adminUsername);
        if (!boardRepository.existsById(id)) {
            throw new BizException(ErrorCode.NOT_FOUND, "版块不存在");
        }
        long posts = postRepository.countByBoardIdAndStatus(id, PostStatus.NORMAL);
        if (posts > 0) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "版块下还有 " + posts + " 篇帖子，不能删除");
        }
        boardRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserDto> users(int page, int size, String adminUsername) {
        authService.requireAdmin(adminUsername);
        int safeSize = size <= 0 ? 20 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize,
                Sort.by(Sort.Order.desc("createdAt")));
        return PageResponse.of(userRepository.findAll(pageable), this::toUserDto);
    }

    @Transactional
    public AdminUserDto mute(Long id, boolean muted, String adminUsername) {
        authService.requireAdmin(adminUsername);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "用户不存在"));
        if (user.getRole() == Role.ADMIN) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "不能禁言管理员");
        }
        user.setStatus(muted ? UserStatus.MUTED : UserStatus.ACTIVE);
        userRepository.save(user);
        return toUserDto(user);
    }

    private AdminUserDto toUserDto(User user) {
        return new AdminUserDto(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                user.getStatus().name(),
                postRepository.countByAuthorIdAndStatus(user.getId(), PostStatus.NORMAL),
                user.getCreatedAt());
    }

    private ReportStatus parseStatus(String status) {
        try {
            return ReportStatus.valueOf(status.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new BizException(ErrorCode.VALIDATION_ERROR, "状态不合法");
        }
    }
}
