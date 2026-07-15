package site.phantom.blog.post;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {
  Optional<Post> findBySlugAndStatus(String slug, PostStatus status);
  boolean existsBySlug(String slug);
  long countByCategoryId(Long categoryId);
  long countByTagsId(Long tagId);
}
