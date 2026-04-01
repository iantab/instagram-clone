package ian.insta_clone.repository;

import ian.insta_clone.entity.Follow;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowRepository extends JpaRepository<Follow, Long> {

  Optional<Follow> findByFollowerIdAndFollowingId(Long followerId, Long followingId);

  boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);

  Page<Follow> findByFollowingIdOrderByCreatedAtDesc(Long followingId, Pageable pageable);

  Page<Follow> findByFollowerIdOrderByCreatedAtDesc(Long followerId, Pageable pageable);
}
