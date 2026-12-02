package com.wanshi.forum.board;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BoardApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("游客可浏览 4 个种子版块")
    void listsSeededBoards() throws Exception {
        mockMvc.perform(get("/api/boards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].name").isNotEmpty());
    }

    @Test
    @DisplayName("版块内帖子分页返回 5 条")
    void listsPostsOfBoard() throws Exception {
        mockMvc.perform(get("/api/boards/1/posts").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    @DisplayName("置顶帖排在最前")
    void pinnedPostComesFirst() throws Exception {
        mockMvc.perform(get("/api/boards/1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].pinned").value(true));
    }

    @Test
    @DisplayName("不存在的版块返回 404")
    void unknownBoardReturns404() throws Exception {
        mockMvc.perform(get("/api/boards/99999/posts"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
