package site.phantom.blog.post;
import jakarta.persistence.*;
@Entity @Table(name = "tag") public class Tag {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String name; @Column(nullable = false, unique = true) private String slug; private String color;
  public Long getId() { return id; } public String getName() { return name; } public void setName(String value) { name = value; } public String getSlug() { return slug; } public void setSlug(String value) { slug = value; }
  public String getColor() { return color; } public void setColor(String value) { color = value; }
}