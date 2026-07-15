package site.phantom.blog.post;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity @Table(name = "post")
public class Post {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false, unique = true) private String slug;
  @Column(nullable = false) private String title;
  @Column(nullable = false) private String summary = "";
  @Column(name = "content_md", nullable = false, columnDefinition = "MEDIUMTEXT") private String contentMd;
  @Column(name = "cover_url") private String coverUrl;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private PostStatus status = PostStatus.DRAFT;
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "category_id") private Category category;
  @ManyToMany(fetch = FetchType.LAZY) @JoinTable(name = "post_tag", joinColumns = @JoinColumn(name = "post_id"), inverseJoinColumns = @JoinColumn(name = "tag_id")) private Set<Tag> tags = new LinkedHashSet<>();
  @Column(name = "published_at") private Instant publishedAt;
  @Column(name = "view_count", nullable = false) private long viewCount;
  @Column(name = "created_at", nullable = false) private Instant createdAt;
  @Column(name = "updated_at", nullable = false) private Instant updatedAt;
  @PrePersist void created() { createdAt = updatedAt = Instant.now(); }
  @PreUpdate void updated() { updatedAt = Instant.now(); }
  public Long getId() { return id; } public String getSlug() { return slug; } public void setSlug(String value) { slug = value; } public String getTitle() { return title; } public void setTitle(String value) { title = value; }
  public String getSummary() { return summary; } public void setSummary(String value) { summary = value; } public String getContentMd() { return contentMd; } public void setContentMd(String value) { contentMd = value; }
  public String getCoverUrl() { return coverUrl; } public void setCoverUrl(String value) { coverUrl = value; } public PostStatus getStatus() { return status; } public void setStatus(PostStatus value) { status = value; }
  public Category getCategory() { return category; } public void setCategory(Category value) { category = value; } public Set<Tag> getTags() { return tags; } public void setTags(Set<Tag> value) { tags = value; }
  public Instant getPublishedAt() { return publishedAt; } public void setPublishedAt(Instant value) { publishedAt = value; } public long getViewCount() { return viewCount; }
}
