package site.phantom.blog.view;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MarkdownRendererTest {
  private final MarkdownRenderer renderer = new MarkdownRenderer();

  @Test
  void rendersMarkdownButEscapesRawHtmlAndUnsafeUrls() {
    String html = renderer.render("# 标题\n\n**加粗** [危险链接](javascript:alert('x'))\n\n<script>alert('x')</script>");

    assertThat(html).contains("<h1>标题</h1>", "<strong>加粗</strong>");
    assertThat(html).doesNotContain("<script>", "javascript:");
  }
}
