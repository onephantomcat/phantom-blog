package site.phantom.blog.view;

import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

/** Renders user-authored Markdown without allowing raw HTML or unsafe URL schemes. */
@Component
public class MarkdownRenderer {
  private final Parser parser = Parser.builder().build();
  private final HtmlRenderer renderer = HtmlRenderer.builder().escapeHtml(true).sanitizeUrls(true).build();

  public String render(String markdown) {
    return renderer.render(parser.parse(markdown == null ? "" : markdown));
  }
}
