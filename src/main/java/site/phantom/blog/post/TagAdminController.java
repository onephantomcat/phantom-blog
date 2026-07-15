package site.phantom.blog.post;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;

@RestController
@RequestMapping("/api/v1/admin/tags")
public class TagAdminController {
  private final TagRepository tags;
  public TagAdminController(TagRepository tags) { this.tags = tags; }

  @GetMapping
  ApiResponse<List<TagView>> list() {
    return ApiResponse.ok(tags.findAll().stream().map(TagView::from).toList());
  }

  @PostMapping
  ApiResponse<TagView> create(@Valid @RequestBody TagRequest request) {
    var tag = new Tag();
    tag.setName(request.name().trim());
    tag.setSlug(request.slug().trim().toLowerCase().replaceAll("\\s+", "-"));
    tag.setColor(request.color() == null ? "" : request.color().trim());
    return ApiResponse.ok(TagView.from(tags.save(tag)));
  }

  @PutMapping("/{id}")
  ApiResponse<TagView> update(@PathVariable long id, @Valid @RequestBody TagRequest request) {
    var tag = tags.findById(id).orElseThrow(() -> new NoSuchElementException("标签不存在"));
    tag.setName(request.name().trim());
    tag.setSlug(request.slug().trim().toLowerCase().replaceAll("\\s+", "-"));
    tag.setColor(request.color() == null ? "" : request.color().trim());
    return ApiResponse.ok(TagView.from(tags.save(tag)));
  }

  @DeleteMapping("/{id}")
  ApiResponse<Void> delete(@PathVariable long id) {
    if (!tags.existsById(id)) throw new NoSuchElementException("标签不存在");
    tags.deleteById(id); return ApiResponse.ok(null);
  }

  public record TagRequest(@NotBlank @Size(max = 80) String name, @NotBlank @Size(max = 80) String slug, @Size(max = 20) String color) {}
  public record TagView(Long id, String name, String slug, String color) {
    static TagView from(Tag tag) { return new TagView(tag.getId(), tag.getName(), tag.getSlug(), tag.getColor()); }
  }
}
