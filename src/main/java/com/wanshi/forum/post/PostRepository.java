package com.wanshi.forum.post;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByBoardIdAndStatus(Long boardId, PostStatus status, Pageable pageable);

    Page<Post> findByStatus(PostStatus status, Pageable pageable);

    long countByBoardIdAndStatus(Long boardId, PostStatus status);

    Page<Post> findByAuthorIdAndStatus(Long authorId, PostStatus status, Pageable pageable);

    long countByAuthorIdAndStatus(Long authorId, PostStatus status);

    @Query("""
            select p from Post p
            where p.status = :status
              and (lower(p.title) like :keyword escape '!'
                   or lower(cast(p.contentMd as string)) like :keyword escape '!')
            """)
    Page<Post> search(@Param("status") PostStatus status,
                      @Param("keyword") String keyword,
                      Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Post p where p.id = :id")
    Optional<Post> findByIdForUpdate(@Param("id") Long id);

    @Modifying
    @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id")
    int increaseViewCount(@Param("id") Long id);
}
