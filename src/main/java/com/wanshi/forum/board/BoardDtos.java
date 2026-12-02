package com.wanshi.forum.board;

public final class BoardDtos {

    private BoardDtos() {
    }

    public record BoardDto(Long id, String name, String slug, String description, long postCount) {
    }
}
