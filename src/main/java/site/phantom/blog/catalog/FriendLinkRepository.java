package site.phantom.blog.catalog;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface FriendLinkRepository extends JpaRepository<FriendLink, Long> {
  List<FriendLink> findByEnabledTrueOrderBySortOrderAscIdAsc();
  boolean existsByUrl(String url);
  boolean existsByUrlAndIdNot(String url, Long id);
}
