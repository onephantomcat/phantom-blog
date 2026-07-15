package site.phantom.blog.catalog;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository;
public interface MusicTrackRepository extends JpaRepository<MusicTrack, Long> { List<MusicTrack> findByEnabledTrueOrderBySortOrderAscIdAsc(); }
