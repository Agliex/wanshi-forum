package com.wanshi.forum.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class PostDtos {

    private PostDtos() {
    }

    public record PostSummaryDto(
            Long id,
            Long boardId,
            String boardName,
            String title,
            String authorNickname,
            int replyCount,
            long viewCount,
            int likeCount,
            boolean pinned,
            boolean featured,
            Instant lastReplyAt,
            Instant createdAt) {
    }

    public record PostDetailDto(
            Long id,
            Long boardId,
            String boardName,
            String title,
            String contentMd,
            String contentHtml,
            String authorNickname,
            String authorUsername,
            int replyCount,
            long viewCount,
            int likeCount,
            boolean liked,
            boolean pinned,
            boolean featured,
            List<String> tags,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record PostCreateRequest(
            @NotNull(message = "请选择版块") Long boardId,
            @NotBlank(message = "标题不能为空")
            @Size(min = 4, max = 100, message = "标题需 4-100 字") String title,
            @NotBlank(message = "正文不能为空")
            @Size(min = 10, max = 20000, message = "正文需 10-20000 字") String contentMd,
            List<@Size(max = 20, message = "标签不能超过 20 字") String> tags) {
    }

    public record PostUpdateRequest(
            @NotBlank(message = "标题不能为空")
            @Size(min = 4, max = 100, message = "标题需 4-100 字") String title,
            @NotBlank(message = "正文不能为空")
            @Size(min = 10, max = 20000, message = "正文需 10-20000 字") String contentMd,
            List<@Size(max = 20, message = "标签不能超过 20 字") String> tags) {
    }

    public record MarkdownRequest(@NotBlank(message = "内容不能为空") String contentMd) {
    }

    public record MarkdownResponse(String html) {
    }

    public record PinRequest(boolean pinned) {
    }

    public record FeatureRequest(boolean featured) {
    }

    public record LikeResponse(boolean liked, int likeCount) {
    }
}
