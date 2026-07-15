package site.phantom.blog.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "admin_user")
public class AdminUser {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false, unique = true) private String username;
  @Column(name = "password_hash", nullable = false) private String passwordHash;
  @Column(nullable = false) private String role = "ADMIN";
  @Column(nullable = false) private boolean enabled = true;
  @Column(name = "last_login_at") private Instant lastLoginAt;
  @Column(name = "created_at", nullable = false) private Instant createdAt;
  @Column(name = "updated_at", nullable = false) private Instant updatedAt;
  @PrePersist void created() { createdAt = updatedAt = Instant.now(); }
  @PreUpdate void updated() { updatedAt = Instant.now(); }
  public Long getId() { return id; } public String getUsername() { return username; } public void setUsername(String value) { username = value; }
  public String getPasswordHash() { return passwordHash; } public void setPasswordHash(String value) { passwordHash = value; }
  public String getRole() { return role; } public void setRole(String value) { role = value; } public boolean isEnabled() { return enabled; }
  public void setEnabled(boolean value) { enabled = value; } public void markLoggedIn() { lastLoginAt = Instant.now(); }
}
