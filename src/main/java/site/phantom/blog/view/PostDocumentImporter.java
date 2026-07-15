package site.phantom.blog.view;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.stream.Collectors;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/** Extracts article text for review in the editor; uploaded files are never persisted. */
@Component
public class PostDocumentImporter {
  private static final long MAX_IMPORT_SIZE = 5 * 1024 * 1024;

  public ImportedPost read(MultipartFile document) throws IOException {
    if (document == null || document.isEmpty()) throw new IllegalArgumentException("请选择要导入的文件。");
    if (document.getSize() > MAX_IMPORT_SIZE) throw new IllegalArgumentException("导入文件不能超过 5 MB。");
    String filename = safeFilename(document.getOriginalFilename());
    String extension = extension(filename);
    String content = switch (extension) {
      case "md", "markdown", "txt" -> new String(document.getBytes(), StandardCharsets.UTF_8);
      case "docx" -> readDocx(document);
      case "doc" -> readDoc(document);
      default -> throw new IllegalArgumentException("仅支持 .md、.markdown、.txt、.docx 和 .doc 文件。");
    };
    if (content.isBlank()) throw new IllegalArgumentException("文件中没有可导入的文字内容。");
    return new ImportedPost(titleFrom(filename), content.trim(), extension);
  }

  private String readDocx(MultipartFile document) throws IOException {
    try (var word = new XWPFDocument(document.getInputStream())) {
      return word.getParagraphs().stream().map(this::paragraphToMarkdown)
        .filter(value -> !value.isBlank()).collect(Collectors.joining("\n\n"));
    }
  }

  private String readDoc(MultipartFile document) throws IOException {
    try (var word = new HWPFDocument(document.getInputStream()); var extractor = new WordExtractor(word)) {
      return extractor.getText();
    }
  }

  private String paragraphToMarkdown(XWPFParagraph paragraph) {
    String text = paragraph.getText().trim();
    if (text.isEmpty()) return "";
    String style = paragraph.getStyle() == null ? "" : paragraph.getStyle().toLowerCase(Locale.ROOT);
    if (style.contains("heading1") || style.contains("heading 1") || style.contains("标题 1")) return "# " + text;
    if (style.contains("heading2") || style.contains("heading 2") || style.contains("标题 2")) return "## " + text;
    return paragraph.getNumID() == null ? text : "- " + text;
  }

  private String safeFilename(String value) {
    String filename = value == null ? "article" : value.replace('\\', '/');
    int slash = filename.lastIndexOf('/');
    return slash >= 0 ? filename.substring(slash + 1) : filename;
  }

  private String extension(String filename) {
    int dot = filename.lastIndexOf('.');
    return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
  }

  private String titleFrom(String filename) {
    int dot = filename.lastIndexOf('.');
    String title = (dot < 0 ? filename : filename.substring(0, dot)).replaceAll("[_-]+", " ").trim();
    return title.isEmpty() ? "未命名文章" : title;
  }

  public record ImportedPost(String title, String content, String extension) { }
}
