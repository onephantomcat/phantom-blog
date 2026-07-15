package site.phantom.blog.interaction;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name = "guestbook_message") public class GuestbookMessage {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String nickname; @Column(nullable = false) private String content;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private MessageStatus status = MessageStatus.PENDING;
  @Column(name = "ip_hash") private String ipHash; @Column(name = "created_at", nullable = false) private Instant createdAt; @Column(name = "updated_at", nullable = false) private Instant updatedAt;
  @PrePersist void created() { createdAt = updatedAt = Instant.now(); } @PreUpdate void updated() { updatedAt = Instant.now(); }
  public Long getId() { return id; } public String getNickname() { return nickname; } public void setNickname(String value) { nickname = value; } public String getContent() { return content; } public void setContent(String value) { content = value; }
  public MessageStatus getStatus() { return status; } public void setStatus(MessageStatus value) { status = value; } public Instant getCreatedAt() { return createdAt; } public void setIpHash(String value) { ipHash = value; }
}
