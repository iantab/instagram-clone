package ian.insta_clone.repository;

import ian.insta_clone.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface PostRepository extends JpaRepository<Post, Long> {

  @Query("SELECT p FROM Post p JOIN FETCH p.user ORDER BY p.createdAt DESC")
  Page<Post> findAllWithUser(Pageable pageable);

  @Query(
      "SELECT p FROM Post p JOIN FETCH p.user WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
  Page<Post> findByUserIdWithUser(Long userId, Pageable pageable);

  @Query("SELECT p FROM Post p JOIN FETCH p.user WHERE p.id = :postId")
  Post findByIdWithUser(Long postId);

  @Modifying
  @Query("UPDATE Post p SET p.likeCount = p.likeCount + :delta WHERE p.id = :postId")
  void adjustLikeCount(Long postId, int delta);

  @Modifying
  @Query("UPDATE Post p SET p.commentCount = p.commentCount + :delta WHERE p.id = :postId")
  void adjustCommentCount(Long postId, int delta);
}
