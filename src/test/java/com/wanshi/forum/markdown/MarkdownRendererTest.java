package com.wanshi.forum.markdown;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();

    @Test
    @DisplayName("渲染加粗与代码块")
    void rendersBasicMarkdown() {
        String html = renderer.render("**加粗** 和 `code`");
        assertThat(html).contains("<strong>加粗</strong>").contains("<code>code</code>");
    }

    @Test
    @DisplayName("script 标签被移除")
    void stripsScriptTag() {
        String html = renderer.render("<script>alert(1)</script>hello");
        assertThat(html).doesNotContain("<script").doesNotContain("alert(1)");
        assertThat(html).contains("hello");
    }

    @Test
    @DisplayName("事件属性被移除")
    void stripsEventHandlers() {
        String html = renderer.render("<img src=x onerror=alert(1)>");
        assertThat(html).doesNotContain("onerror");
    }

    @Test
    @DisplayName("保留安全链接")
    void keepsSafeLinks() {
        String html = renderer.render("[示例](https://example.com)");
        assertThat(html).contains("href=\"https://example.com\"");
    }

    @Test
    @DisplayName("javascript: 协议被阻断")
    void blocksJavascriptProtocol() {
        String html = renderer.render("[x](javascript:alert(1))");
        assertThat(html).doesNotContain("javascript:");
    }
}
