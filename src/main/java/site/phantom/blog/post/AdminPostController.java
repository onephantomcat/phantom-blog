package site.phantom.blog.post;
import jakarta.validation.Valid; import jakarta.validation.constraints.Max; import jakarta.validation.constraints.Min; import org.springframework.web.bind.annotation.*; import site.phantom.blog.common.ApiResponse;
@RestController @RequestMapping("/api/v1/admin/posts") public class AdminPostController {
  private final PostService service; public AdminPostController(PostService service) { this.service = service; }
  @GetMapping ApiResponse<PostDtos.PageEnvelope<PostDtos.PostView>> list(@RequestParam(defaultValue = "1") @Min(1) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) { return ApiResponse.ok(service.adminList(page, size)); }
  @PostMapping ApiResponse<PostDtos.PostView> create(@Valid @RequestBody PostDtos.PostRequest request) { return ApiResponse.ok(service.create(request)); }
  @PutMapping("/{id}") ApiResponse<PostDtos.PostView> update(@PathVariable long id, @Valid @RequestBody PostDtos.PostRequest request) { return ApiResponse.ok(service.update(id, request)); }
  @DeleteMapping("/{id}") ApiResponse<Void> delete(@PathVariable long id) { service.delete(id); return ApiResponse.ok(null); }
}
