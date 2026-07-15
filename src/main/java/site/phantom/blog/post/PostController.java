package site.phantom.blog.post;
import jakarta.validation.constraints.Max; import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;
@RestController @RequestMapping("/api/v1/posts") public class PostController {
  private final PostService service; public PostController(PostService service) { this.service = service; }
  @GetMapping ApiResponse<PostDtos.PageEnvelope<PostDtos.PostView>> list(@RequestParam(defaultValue = "1") @Min(1) int page, @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size, @RequestParam(required = false) String q, @RequestParam(required = false) String category, @RequestParam(required = false) String tag) { return ApiResponse.ok(service.publicList(page, size, q, category, tag)); }
  @GetMapping("/{slug}") ApiResponse<PostDtos.PostView> detail(@PathVariable String slug) { return ApiResponse.ok(service.publicDetail(slug)); }
}
