package com.wanshi.forum.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record BoardRequest(
            @NotBlank(message = "版块名称不能为空")
            @Size(max = 30, message = "版块名称不能超过 30 字") String name,
            @NotBlank(message = "标识不能为空")
            @Size(max = 30, message = "标识不能超过 30 字") String slug,
            @Size(max = 200, message = "描述不能超过 200 字") String description,
            int sortOrder) {
    }

    public record MuteRequest(boolean muted) {
    }

    public record HandleRequest(String status) {
    }

    public record AdminUserDto(
            Long id,
            String username,
            String nickname,
            String role,
            String status,
            long postCount,
            Instant createdAt) {
    }

    public record StatsDto(
            long todayPosts,
            long totalPosts,
            long totalUsers,
            long totalReplies,
            long pendingReports,
            java.util.List<com.wanshi.forum.post.PostDtos.PostSummaryDto> hotPosts) {
    }
}
