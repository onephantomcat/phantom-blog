package site.phantom.blog.post;
import jakarta.persistence.*;
@Entity @Table(name = "category") public class Category {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String name; @Column(nullable = false, unique = true) private String slug; @Column(name = "sort_order", nullable = false) private int sortOrder;
  public Long getId() { return id; } public String getName() { return name; } public void setName(String value) { name = value; } public String getSlug() { return slug; } public void setSlug(String value) { slug = value; }
  public int getSortOrder() { return sortOrder; } public void setSortOrder(int value) { sortOrder = value; }
}