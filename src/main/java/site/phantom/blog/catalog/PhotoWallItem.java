package site.phantom.blog.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "photo_wall_item")
public class PhotoWallItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 120)
  private String title;

  @Column(name = "image_url", nullable = false, length = 1000)
  private String imageUrl;

  @Column(length = 120)
  private String location;

  @Column(name = "taken_on")
  private LocalDate takenOn;

  @Column(nullable = false, length = 500)
  private String description = "";

  @Column(nullable = false)
  private boolean enabled = true;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  void created() { createdAt = updatedAt = Instant.now(); }

  @PreUpdate
  void updated() { updatedAt = Instant.now(); }

  public Long getId() { return id; }
  public String getTitle() { return title; }
  public void setTitle(String value) { title = value; }
  public String getImageUrl() { return imageUrl; }
  public void setImageUrl(String value) { imageUrl = value; }
  public String getLocation() { return location; }
  public void setLocation(String value) { location = value; }
  public LocalDate getTakenOn() { return takenOn; }
  public void setTakenOn(LocalDate value) { takenOn = value; }
  public String getDescription() { return description; }
  public void setDescription(String value) { description = value; }
  public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean value) { enabled = value; }
  public int getSortOrder() { return sortOrder; }
  public void setSortOrder(int value) { sortOrder = value; }
}
