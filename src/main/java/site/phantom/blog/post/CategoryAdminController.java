package site.phantom.blog.post;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;

@RestController
@RequestMapping("/api/v1/admin/categories")
public class CategoryAdminController {
  private final CategoryRepository categories;
  public CategoryAdminController(CategoryRepository categories) { this.categories = categories; }

  @GetMapping
  ApiResponse<List<CategoryView>> list() {
    return ApiResponse.ok(categories.findAll().stream().map(CategoryView::from).toList());
  }

  @PostMapping
  ApiResponse<CategoryView> create(@Valid @RequestBody CategoryRequest request) {
    var cat = new Category();
    cat.setName(request.name().trim());
    cat.setSlug(request.slug().trim().toLowerCase().replaceAll("\\s+", "-"));
    cat.setSortOrder(request.sortOrder());
    return ApiResponse.ok(CategoryView.from(categories.save(cat)));
  }

  @PutMapping("/{id}")
  ApiResponse<CategoryView> update(@PathVariable long id, @Valid @RequestBody CategoryRequest request) {
    var cat = categories.findById(id).orElseThrow(() -> new NoSuchElementException("分类不存在"));
    cat.setName(request.name().trim());
    cat.setSlug(request.slug().trim().toLowerCase().replaceAll("\\s+", "-"));
    cat.setSortOrder(request.sortOrder());
    return ApiResponse.ok(CategoryView.from(categories.save(cat)));
  }

  @DeleteMapping("/{id}")
  ApiResponse<Void> delete(@PathVariable long id) {
    if (!categories.existsById(id)) throw new NoSuchElementException("分类不存在");
    categories.deleteById(id); return ApiResponse.ok(null);
  }

  public record CategoryRequest(@NotBlank @Size(max = 80) String name, @NotBlank @Size(max = 80) String slug, int sortOrder) {}
  public record CategoryView(Long id, String name, String slug, int sortOrder) {
    static CategoryView from(Category cat) { return new CategoryView(cat.getId(), cat.getName(), cat.getSlug(), cat.getSortOrder()); }
  }
}
