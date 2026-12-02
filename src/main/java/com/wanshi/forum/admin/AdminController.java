package com.wanshi.forum.admin;

import com.wanshi.forum.board.Board;
import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.admin.AdminDtos.AdminUserDto;
import static com.wanshi.forum.admin.AdminDtos.BoardRequest;
import static com.wanshi.forum.admin.AdminDtos.HandleRequest;
import static com.wanshi.forum.admin.AdminDtos.MuteRequest;
import static com.wanshi.forum.report.ReportDtos.ReportDto;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/reports")
    public PageResponse<ReportDto> reports(@RequestParam(required = false) String status,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size,
                                           Authentication authentication) {
        return adminService.reports(status, page, size, username(authentication));
    }

    @PostMapping("/reports/{id}/handle")
    public ReportDto handle(@PathVariable Long id,
                            @RequestBody HandleRequest request,
                            Authentication authentication) {
        return adminService.handle(id, request.status(), username(authentication));
    }

    @PostMapping("/boards")
    public ResponseEntity<Board> createBoard(@Valid @RequestBody BoardRequest request,
                                             Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.createBoard(username(authentication), request));
    }

    @PatchMapping("/boards/{id}")
    public Board updateBoard(@PathVariable Long id,
                             @Valid @RequestBody BoardRequest request,
                             Authentication authentication) {
        return adminService.updateBoard(id, username(authentication), request);
    }

    @DeleteMapping("/boards/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id, Authentication authentication) {
        adminService.deleteBoard(id, username(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public PageResponse<AdminUserDto> users(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size,
                                            Authentication authentication) {
        return adminService.users(page, size, username(authentication));
    }

    @PostMapping("/users/{id}/mute")
    public AdminUserDto mute(@PathVariable Long id,
                             @RequestBody MuteRequest request,
                             Authentication authentication) {
        return adminService.mute(id, request.muted(), username(authentication));
    }

    private String username(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return authentication.getName();
    }
}
