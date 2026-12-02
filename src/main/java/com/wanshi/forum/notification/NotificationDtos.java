package com.wanshi.forum.notification;

import java.time.Instant;
import java.util.List;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationDto(
            Long id,
            String type,
            Long postId,
            String postTitle,
            Long replyId,
            String actorNickname,
            boolean read,
            Instant createdAt) {
    }

    public record NotificationPage(List<NotificationDto> items, int page, int size,
                                   long total, int totalPages, long unreadCount) {
    }
}
