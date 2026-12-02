package com.wanshi.forum.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PostApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String aliceToken;
    private String bobToken;

    @BeforeEach
    void login() throws Exception {
        aliceToken = loginAs("alice");
        bobToken = loginAs("bob");
    }

    private String loginAs(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", username, "password", "demo1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    @DisplayName("发帖成功并返回消毒后的 HTML 与标签")
    void createPost() throws Exception {
        Map<String, Object> payload = Map.of(
                "boardId", 4,
                "title", "Sprint2 自动化测试帖",
                "contentMd", "# 标题\n\n正文 **加粗** <script>alert(1)</script>",
                "tags", List.of("测试", "Sprint2"));

        MvcResult result = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Sprint2 自动化测试帖"))
                .andExpect(jsonPath("$.tags.length()").value(2))
                .andReturn();

        String body = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);

        String html = JsonPath.read(body, "$.contentHtml");
        org.assertj.core.api.Assertions.assertThat(html)
                .contains("<strong>加粗</strong>")
                .doesNotContain("<script");
    }

    @Test
    @DisplayName("标题过短返回 400")
    void rejectsShortTitle() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "boardId", 4, "title", "短", "contentMd", "正文内容足够长的测试文本"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("未登录发帖返回 401")
    void rejectsAnonymousPost() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "boardId", 4, "title", "匿名发帖", "contentMd", "正文内容足够长的测试文本"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("回复楼层从 1 递增，非作者编辑返回 403")
    void replyFloorAndEditPermission() throws Exception {
        Map<String, Object> payload = Map.of(
                "boardId", 4,
                "title", "楼层测试帖标题",
                "contentMd", "这是用于测试楼层号的正文内容。");
        String created = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number postId = JsonPath.read(created, "$.id");

        mockMvc.perform(post("/api/posts/" + postId + "/replies")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("contentMd", "第一条回复"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.floorNo").value(1));

        mockMvc.perform(post("/api/posts/" + postId + "/replies")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("contentMd", "第二条回复"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.floorNo").value(2));

        mockMvc.perform(get("/api/posts/" + postId + "/replies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2));

        mockMvc.perform(patch("/api/posts/" + postId)
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "title", "被别人改标题", "contentMd", "被别人修改的正文内容。"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
