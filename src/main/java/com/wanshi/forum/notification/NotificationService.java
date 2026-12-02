package com.wanshi.forum.notification;

import com.wanshi.forum.common.BizException;
import com.wanshi.forum.common.ErrorCode;
import com.wanshi.forum.post.Post;
import com.wanshi.forum.post.PostStatus;
import com.wanshi.forum.reply.Reply;
import com.wanshi.forum.user.AuthService;
import com.wanshi.forum.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.wanshi.forum.notification.NotificationDtos.NotificationDto;
import static com.wanshi.forum.notification.NotificationDtos.NotificationPage;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final AuthService authService;

    public NotificationService(NotificationRepository notificationRepository, AuthService authService) {
        this.notificationRepository = notificationRepository;
        this.authService = authService;
    }

    /**
     * 回复通知：被回复者 = 帖子作者；自己回复自己不通知。
     */
    @Transactional
    public void notifyReply(Post post, Reply reply) {
        if (post.getAuthor().getId().equals(reply.getAuthor().getId())) {
            return;
        }
        if (post.getStatus() != PostStatus.NORMAL) {
            return;
        }
        Notification notification = new Notification();
        notification.setRecipient(post.getAuthor());
        notification.setActor(reply.getAuthor());
        notification.setType(NotificationType.REPLY);
        notification.setPost(post);
        notification.setReplyId(reply.getId());
        notification.setRead(false);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public NotificationPage page(String username, int page, int size) {
        User user = authService.requireByUsername(username);
        int safeSize = size <= 0 ? 20 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);
        Page<Notification> result = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(user.getId(), pageable);
        List<NotificationDto> items = result.getContent().stream().map(this::toDto).toList();
        return new NotificationPage(items, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(),
                notificationRepository.countByRecipientIdAndReadFalse(user.getId()));
    }

    @Transactional(readOnly = true)
    public long unreadCount(String username) {
        User user = authService.requireByUsername(username);
        return notificationRepository.countByRecipientIdAndReadFalse(user.getId());
    }

    @Transactional
    public void markAllRead(String username) {
        User user = authService.requireByUsername(username);
        notificationRepository.markAllRead(user.getId());
    }

    @Transactional
    public void markRead(Long id, String username) {
        User user = authService.requireByUsername(username);
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "通知不存在"));
        if (!notification.getRecipient().getId().equals(user.getId())) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationDto toDto(Notification notification) {
        return new NotificationDto(
                notification.getId(),
                notification.getType().name(),
                notification.getPost().getId(),
                notification.getPost().getTitle(),
                notification.getReplyId(),
                notification.getActor().getNickname(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}
