package site.phantom.blog.interaction;
import org.springframework.data.domain.Page; import org.springframework.data.domain.Pageable; import org.springframework.data.jpa.repository.JpaRepository;
public interface GuestbookRepository extends JpaRepository<GuestbookMessage, Long> { Page<GuestbookMessage> findByStatusOrderByCreatedAtDesc(MessageStatus status, Pageable pageable); }
