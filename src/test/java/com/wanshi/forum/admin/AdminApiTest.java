package com.wanshi.forum.admin;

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
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String admin;
    private String alice;
    private String bob;

    @BeforeEach
    void login() throws Exception {
        admin = login("admin");
        alice = login("alice");
        bob = login("bob");
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", username, "password", "demo1234"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    @DisplayName("举报 → 后台待处理 → 处理为已解决")
    void reportFlow() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + alice)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "boardId", 4,
                                "title", "S4 举报流程测试帖",
                                "contentMd", "这是用于举报流程测试的正文内容。"))))
                .andExpect(status().isCreated())
                .andReturn();
        String body = new String(created.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        Number postId = JsonPath.read(body, "$.id");

        String reportBody = mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + bob)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "targetType", "POST",
                                "targetId", postId,
                                "reason", "SPAM",
                                "detail", "疑似广告"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        Number reportId = JsonPath.read(reportBody, "$.id");

        mockMvc.perform(get("/api/admin/reports")
                        .header("Authorization", "Bearer " + admin)
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(post("/api/admin/reports/" + reportId + "/handle")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.handlerNickname").isNotEmpty());
    }

    @Test
    @DisplayName("普通用户访问后台返回 403")
    void nonAdminForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/reports").header("Authorization", "Bearer " + alice))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + alice))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("版块创建、修改、删除（空版块）")
    void boardCrud() throws Exception {
        String created = mockMvc.perform(post("/api/admin/boards")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "name", "测试版块",
                                "slug", "test-board",
                                "description", "仅用于自动化测试",
                                "sortOrder", 99))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("测试版块"))
                .andReturn().getResponse().getContentAsString();
        Number boardId = JsonPath.read(created, "$.id");

        mockMvc.perform(patch("/api/admin/boards/" + boardId)
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "name", "测试版块改",
                                "slug", "test-board",
                                "description", "修改后的描述",
                                "sortOrder", 98))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("测试版块改"));

        mockMvc.perform(delete("/api/admin/boards/" + boardId)
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("有帖子的版块不能删除")
    void cannotDeleteBoardWithPosts() throws Exception {
        mockMvc.perform(delete("/api/admin/boards/1").header("Authorization", "Bearer " + admin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("禁言用户后不能发帖，解禁后恢复")
    void muteAndUnmute() throws Exception {
        String users = mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + admin)
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        java.util.List<Integer> ids = JsonPath.read(users, "$.items[?(@.username=='carol')].id");
        Number carolId = ids.get(0);

        mockMvc.perform(post("/api/admin/users/" + carolId + "/mute")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"muted\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MUTED"));

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + login("carol"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "boardId", 4,
                                "title", "被禁言用户的发帖尝试",
                                "contentMd", "这段正文应该被拒绝，因为用户被禁言。"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("USER_MUTED"));

        mockMvc.perform(post("/api/admin/users/" + carolId + "/mute")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"muted\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("站点统计返回数字与热帖")
    void statsWorks() throws Exception {
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPosts").isNumber())
                .andExpect(jsonPath("$.totalUsers").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$.hotPosts").isArray());
    }
}
