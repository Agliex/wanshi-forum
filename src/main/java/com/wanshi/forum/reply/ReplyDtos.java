package com.wanshi.forum.reply;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ReplyDtos {

    private ReplyDtos() {
    }

    public record ReplyDto(
            Long id,
            int floorNo,
            String authorNickname,
            String authorUsername,
            String contentHtml,
            Instant createdAt) {
    }

    public record ReplyCreateRequest(
            @NotBlank(message = "回复内容不能为空")
            @Size(min = 2, max = 5000, message = "回复需 2-5000 字") String contentMd) {
    }
}
