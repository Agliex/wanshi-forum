package com.wanshi.forum.report;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ReportDtos {

    private ReportDtos() {
    }

    public record ReportCreateRequest(
            @NotNull(message = "请选择举报对象类型") TargetType targetType,
            @NotNull(message = "举报对象不能为空") Long targetId,
            @NotNull(message = "请选择举报原因") ReportReason reason,
            @Size(max = 200, message = "补充说明不能超过 200 字") String detail) {
    }

    public record ReportDto(
            Long id,
            String targetType,
            Long targetId,
            String targetLabel,
            String reporterNickname,
            String reason,
            String detail,
            String status,
            Instant createdAt,
            String handlerNickname,
            Instant handledAt) {
    }
}
