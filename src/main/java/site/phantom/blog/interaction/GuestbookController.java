package site.phantom.blog.interaction;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.NoSuchElementException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;
import site.phantom.blog.post.PostDtos.PageEnvelope;

@RestController @RequestMapping("/api/v1")
public class GuestbookController {
  private final GuestbookRepository messages; public GuestbookController(GuestbookRepository messages) { this.messages = messages; }
  @GetMapping("/guestbook") ApiResponse<PageEnvelope<MessageView>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
    page = Math.max(1, page); size = Math.min(50, Math.max(1, size)); var result = messages.findByStatusOrderByCreatedAtDesc(MessageStatus.APPROVED, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    return ApiResponse.ok(new PageEnvelope<>(result.getContent().stream().map(MessageView::from).toList(), page, size, result.getTotalElements(), result.getTotalPages()));
  }
  @PostMapping("/guestbook") ApiResponse<MessageView> create(@Valid @RequestBody MessageRequest request, HttpServletRequest http) {
    var message = new GuestbookMessage(); message.setNickname(request.nickname() == null || request.nickname().isBlank() ? "匿名访客" : request.nickname().trim()); message.setContent(request.content().trim()); message.setIpHash(hash(http.getRemoteAddr())); messages.save(message);
    return ApiResponse.accepted("留言已收到，审核后将公开展示", MessageView.from(message));
  }
  @GetMapping("/admin/guestbook") ApiResponse<PageEnvelope<MessageView>> adminList(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "30") int size) {
    page = Math.max(1, page); size = Math.min(50, Math.max(1, size)); var result = messages.findAll(PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    return ApiResponse.ok(new PageEnvelope<>(result.getContent().stream().map(MessageView::from).toList(), page, size, result.getTotalElements(), result.getTotalPages()));
  }
  @PatchMapping("/admin/guestbook/{id}") ApiResponse<MessageView> review(@PathVariable long id, @RequestBody ReviewRequest request) {
    var message = messages.findById(id).orElseThrow(() -> new NoSuchElementException("留言不存在")); message.setStatus(request.status()); return ApiResponse.ok(MessageView.from(messages.save(message)));
  }
  public record MessageRequest(@Size(max = 50) String nickname, @NotBlank @Size(max = 300) String content) { }
  public record ReviewRequest(MessageStatus status) { }
  public record MessageView(Long id, String nickname, String content, String status, Instant createdAt) { static MessageView from(GuestbookMessage value) { return new MessageView(value.getId(), value.getNickname(), value.getContent(), value.getStatus().name(), value.getCreatedAt()); } }
  private String hash(String ip) { try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(ip.getBytes(StandardCharsets.UTF_8))); } catch (Exception error) { return ""; } }
}
