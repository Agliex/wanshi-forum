package com.wanshi.forum.reply;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplyRepository extends JpaRepository<Reply, Long> {

    Page<Reply> findByPostIdAndStatus(Long postId, ReplyStatus status, Pageable pageable);

    long countByPostIdAndStatus(Long postId, ReplyStatus status);

    long countByAuthorIdAndStatus(Long authorId, ReplyStatus status);

    long countByStatus(ReplyStatus status);
}
