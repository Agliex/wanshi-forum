package com.wanshi.forum.board;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardRepository extends JpaRepository<Board, Long> {

    List<Board> findAllByOrderBySortOrderAsc();

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}
