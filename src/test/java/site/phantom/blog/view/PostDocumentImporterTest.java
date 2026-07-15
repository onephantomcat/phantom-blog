package site.phantom.blog.view;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class PostDocumentImporterTest {
  private final PostDocumentImporter importer = new PostDocumentImporter();

  @Test
  void importsUtf8MarkdownAndUsesFilenameAsTitle() throws Exception {
    var file = new MockMultipartFile("document", "星海记录.md", "text/markdown", "# 星海\n\n正文".getBytes());
    var imported = importer.read(file);
    assertThat(imported.title()).isEqualTo("星海记录");
    assertThat(imported.content()).isEqualTo("# 星海\n\n正文");
  }

  @Test
  void extractsTextFromDocx() throws Exception {
    var output = new ByteArrayOutputStream();
    try (var word = new XWPFDocument()) { word.createParagraph().createRun().setText("来自 Word 的正文"); word.write(output); }
    var file = new MockMultipartFile("document", "记录.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", output.toByteArray());
    assertThat(importer.read(file).content()).isEqualTo("来自 Word 的正文");
  }
}
