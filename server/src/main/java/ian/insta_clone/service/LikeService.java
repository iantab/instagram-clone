package ian.insta_clone.service;

import ian.insta_clone.entity.Like;
import ian.insta_clone.entity.Post;
import ian.insta_clone.entity.User;
import ian.insta_clone.repository.LikeRepository;
import ian.insta_clone.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {

  private final LikeRepository likeRepository;
  private final PostRepository postRepository;

  public LikeService(LikeRepository likeRepository, PostRepository postRepository) {
    this.likeRepository = likeRepository;
    this.postRepository = postRepository;
  }

  @Transactional
  public void likePost(Long postId, Long userId) {
    if (likeRepository.existsByPostIdAndUserId(postId, userId)) {
      return;
    }
    Like like = new Like();
    Post postRef = new Post();
    postRef.setId(postId);
    like.setPost(postRef);
    User userRef = new User();
    userRef.setId(userId);
    like.setUser(userRef);
    likeRepository.save(like);
    postRepository.adjustLikeCount(postId, 1);
  }

  @Transactional
  public void unlikePost(Long postId, Long userId) {
    likeRepository
        .findByPostIdAndUserId(postId, userId)
        .ifPresent(
            like -> {
              likeRepository.delete(like);
              postRepository.adjustLikeCount(postId, -1);
            });
  }
}
