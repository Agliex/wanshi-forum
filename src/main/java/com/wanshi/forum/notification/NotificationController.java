package com.wanshi.forum.notification;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.wanshi.forum.notification.NotificationDtos.NotificationPage;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationPage page(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "20") int size,
                                 Authentication authentication) {
        return notificationService.page(username(authentication), page, size);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(Authentication authentication) {
        return Map.of("count", notificationService.unreadCount(username(authentication)));
    }

    @PostMapping("/read-all")
    public Map<String, Boolean> readAll(Authentication authentication) {
        notificationService.markAllRead(username(authentication));
        return Map.of("ok", true);
    }

    @PostMapping("/{id}/read")
    public Map<String, Boolean> read(@PathVariable Long id, Authentication authentication) {
        notificationService.markRead(id, username(authentication));
        return Map.of("ok", true);
    }

    private String username(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return authentication.getName();
    }
}
