package site.phantom.blog.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "friend_link")
public class FriendLink {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String name; @Column(nullable = false) private String url;
  @Column(name = "avatar_url") private String avatarUrl; @Column(nullable = false) private String description = "";
  @Column(nullable = false) private boolean enabled = true; @Column(name = "sort_order", nullable = false) private int sortOrder;
  @Column(name = "created_at", nullable = false) private Instant createdAt; @Column(name = "updated_at", nullable = false) private Instant updatedAt;
  @PrePersist void created() { createdAt = updatedAt = Instant.now(); } @PreUpdate void updated() { updatedAt = Instant.now(); }
  public Long getId() { return id; } public String getName() { return name; } public void setName(String value) { name = value; } public String getUrl() { return url; } public void setUrl(String value) { url = value; }
  public String getAvatarUrl() { return avatarUrl; } public void setAvatarUrl(String value) { avatarUrl = value; } public String getDescription() { return description; } public void setDescription(String value) { description = value; }
  public boolean isEnabled() { return enabled; } public void setEnabled(boolean value) { enabled = value; } public int getSortOrder() { return sortOrder; } public void setSortOrder(int value) { sortOrder = value; }
}
