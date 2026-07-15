package site.phantom.blog.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class PostDtos {
  private PostDtos() { }
  public record PostView(Long id, String slug, String title, String summary, String contentMd, String coverUrl, String status, String category, List<String> tags, Instant publishedAt, long viewCount) {
    static PostView from(Post post) { return new PostView(post.getId(), post.getSlug(), post.getTitle(), post.getSummary(), post.getContentMd(), post.getCoverUrl(), post.getStatus().name(), post.getCategory() == null ? null : post.getCategory().getName(), post.getTags().stream().map(Tag::getName).toList(), post.getPublishedAt(), post.getViewCount()); }
  }
  public record PostRequest(@NotBlank @Size(max = 160) String slug, @NotBlank @Size(max = 200) String title, @Size(max = 500) String summary, @NotBlank String contentMd, @Size(max = 1000) String coverUrl, String category, List<String> tags, PostStatus status) { }
  public record PageEnvelope<T>(List<T> items, int page, int size, long total, int totalPages) { }
}
