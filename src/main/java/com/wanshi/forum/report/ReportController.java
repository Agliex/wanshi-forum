package com.wanshi.forum.report;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.wanshi.forum.report.ReportDtos.ReportCreateRequest;
import static com.wanshi.forum.report.ReportDtos.ReportDto;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportDto> create(@Valid @RequestBody ReportCreateRequest request,
                                            Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.create(authentication.getName(), request));
    }
}
