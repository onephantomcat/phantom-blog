package site.phantom.blog.post;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {
  private final PostRepository posts; private final CategoryRepository categories; private final TagRepository tags;
  public PostService(PostRepository posts, CategoryRepository categories, TagRepository tags) { this.posts = posts; this.categories = categories; this.tags = tags; }
  @Transactional(readOnly = true)
  public PostDtos.PageEnvelope<PostDtos.PostView> publicList(int page, int size, String q, String category, String tag) {
    var result = posts.findAll(publicSpec(q, category, tag), PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "publishedAt")));
    return new PostDtos.PageEnvelope<>(result.getContent().stream().map(PostDtos.PostView::from).toList(), page, size, result.getTotalElements(), result.getTotalPages());
  }
  @Transactional(readOnly = true)
  public PostDtos.PostView publicDetail(String slug) { return PostDtos.PostView.from(posts.findBySlugAndStatus(slug, PostStatus.PUBLISHED).orElseThrow(() -> new NoSuchElementException("文章不存在"))); }
  @Transactional(readOnly = true)
  public PostDtos.PageEnvelope<PostDtos.PostView> adminList(int page, int size) {
    var result = posts.findAll(PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt")));
    return new PostDtos.PageEnvelope<>(result.getContent().stream().map(PostDtos.PostView::from).toList(), page, size, result.getTotalElements(), result.getTotalPages());
  }
  @Transactional(readOnly = true)
  public PostDtos.PageEnvelope<PostDtos.PostView> adminList(int page, int size, String q, String category, String status) {
    var result = posts.findAll(adminSpec(q, category, status), PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "updatedAt")));
    return new PostDtos.PageEnvelope<>(result.getContent().stream().map(PostDtos.PostView::from).toList(), page, size, result.getTotalElements(), result.getTotalPages());
  }
  @Transactional(readOnly = true)
  public PostDtos.PostView adminDetail(long id) { return PostDtos.PostView.from(posts.findById(id).orElseThrow(() -> new NoSuchElementException("文章不存在"))); }
  @Transactional
  public PostDtos.PostView create(PostDtos.PostRequest request) {
    if (posts.existsBySlug(request.slug())) throw new IllegalArgumentException("slug 已被使用");
    var post = new Post(); apply(post, request); return PostDtos.PostView.from(posts.save(post));
  }
  @Transactional
  public PostDtos.PostView update(long id, PostDtos.PostRequest request) {
    var post = posts.findById(id).orElseThrow(() -> new NoSuchElementException("文章不存在"));
    if (!post.getSlug().equals(request.slug()) && posts.existsBySlug(request.slug())) throw new IllegalArgumentException("slug 已被使用");
    apply(post, request); return PostDtos.PostView.from(posts.save(post));
  }
  @Transactional public void delete(long id) { if (!posts.existsById(id)) throw new NoSuchElementException("文章不存在"); posts.deleteById(id); }
  private Specification<Post> publicSpec(String q, String category, String tag) { return (root, query, cb) -> {
    var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>(); predicates.add(cb.equal(root.get("status"), PostStatus.PUBLISHED));
    if (q != null && !q.isBlank()) { String like = "%" + q.trim().toLowerCase(Locale.ROOT) + "%"; predicates.add(cb.or(cb.like(cb.lower(root.get("title")), like), cb.like(cb.lower(root.get("summary")), like))); }
    if (category != null && !category.isBlank()) predicates.add(cb.equal(root.join("category").get("slug"), category));
    if (tag != null && !tag.isBlank()) { query.distinct(true); predicates.add(cb.equal(root.join("tags").get("slug"), tag)); }
    return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
  }; }
  private Specification<Post> adminSpec(String q, String category, String status) { return (root, query, cb) -> {
    var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
    if (q != null && !q.isBlank()) { String like = "%" + q.trim().toLowerCase(Locale.ROOT) + "%"; predicates.add(cb.or(cb.like(cb.lower(root.get("title")), like), cb.like(cb.lower(root.get("summary")), like))); }
    if (category != null && !category.isBlank()) predicates.add(cb.equal(root.join("category").get("slug"), category));
    if (status != null && !status.isBlank()) { try { predicates.add(cb.equal(root.get("status"), PostStatus.valueOf(status.toUpperCase()))); } catch (IllegalArgumentException ignored) { } }
    return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
  }; }
  private void apply(Post post, PostDtos.PostRequest request) {
    post.setSlug(request.slug().trim()); post.setTitle(request.title().trim()); post.setSummary(request.summary() == null ? "" : request.summary().trim()); post.setContentMd(request.contentMd()); post.setCoverUrl(blankToNull(request.coverUrl())); post.setStatus(request.status() == null ? PostStatus.DRAFT : request.status());
    post.setCategory(blankToNull(request.category()) == null ? null : findOrCreateCategory(request.category()));
    Set<Tag> assigned = new LinkedHashSet<>(); if (request.tags() != null) request.tags().stream().map(String::trim).filter(value -> !value.isBlank()).distinct().forEach(value -> assigned.add(findOrCreateTag(value))); post.setTags(assigned);
    post.setPublishedAt(post.getStatus() == PostStatus.PUBLISHED && post.getPublishedAt() == null ? Instant.now() : post.getStatus() == PostStatus.PUBLISHED ? post.getPublishedAt() : null);
  }
  private Category findOrCreateCategory(String name) { String slug = slug(name); return categories.findBySlug(slug).orElseGet(() -> { var item = new Category(); item.setName(name.trim()); item.setSlug(slug); return categories.save(item); }); }
  private Tag findOrCreateTag(String name) { String slug = slug(name); return tags.findBySlug(slug).orElseGet(() -> { var item = new Tag(); item.setName(name.trim()); item.setSlug(slug); return tags.save(item); }); }
  private String slug(String value) { return value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-"); }
  private String blankToNull(String value) { return value == null || value.isBlank() ? null : value; }
}
