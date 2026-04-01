package ian.insta_clone.repository;

import ian.insta_clone.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  boolean existsByUsername(String username);

  boolean existsByEmail(String email);

  @Modifying
  @Query("UPDATE User u SET u.postCount = u.postCount + :delta WHERE u.id = :userId")
  void adjustPostCount(Long userId, int delta);

  @Modifying
  @Query("UPDATE User u SET u.followerCount = u.followerCount + :delta WHERE u.id = :userId")
  void adjustFollowerCount(Long userId, int delta);

  @Modifying
  @Query("UPDATE User u SET u.followingCount = u.followingCount + :delta WHERE u.id = :userId")
  void adjustFollowingCount(Long userId, int delta);
}
