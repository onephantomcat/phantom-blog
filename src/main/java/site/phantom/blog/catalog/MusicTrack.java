package site.phantom.blog.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "music_track")
public class MusicTrack {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String title; @Column(nullable = false) private String artist = "";
  @Column(name = "cover_url") private String coverUrl; @Column(name = "source_url") private String sourceUrl;
  @Column(nullable = false) private boolean enabled = true; @Column(name = "sort_order", nullable = false) private int sortOrder;
  @Column(name = "created_at", nullable = false) private Instant createdAt; @Column(name = "updated_at", nullable = false) private Instant updatedAt;
  @PrePersist void created() { createdAt = updatedAt = Instant.now(); } @PreUpdate void updated() { updatedAt = Instant.now(); }
  public Long getId() { return id; } public String getTitle() { return title; } public void setTitle(String value) { title = value; } public String getArtist() { return artist; } public void setArtist(String value) { artist = value; }
  public String getCoverUrl() { return coverUrl; } public void setCoverUrl(String value) { coverUrl = value; } public String getSourceUrl() { return sourceUrl; } public void setSourceUrl(String value) { sourceUrl = value; }
  public boolean isEnabled() { return enabled; } public void setEnabled(boolean value) { enabled = value; } public int getSortOrder() { return sortOrder; } public void setSortOrder(int value) { sortOrder = value; }
}
