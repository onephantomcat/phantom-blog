package site.phantom.blog.catalog;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoWallRepository extends JpaRepository<PhotoWallItem, Long> {
  List<PhotoWallItem> findByEnabledTrueOrderBySortOrderAscIdAsc();
}
