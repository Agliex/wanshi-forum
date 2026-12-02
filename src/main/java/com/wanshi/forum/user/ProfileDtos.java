package com.wanshi.forum.user;

import java.time.Instant;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record UserProfileDto(
            Long id,
            String username,
            String nickname,
            String role,
            long postCount,
            long replyCount,
            Instant joinedAt) {
    }
}
