package ian.insta_clone.service;

import ian.insta_clone.dto.request.CreatePostRequest;
import ian.insta_clone.dto.response.PostResponse;
import ian.insta_clone.entity.Post;
import ian.insta_clone.entity.User;
import ian.insta_clone.exception.ResourceNotFoundException;
import ian.insta_clone.exception.UnauthorizedException;
import ian.insta_clone.repository.LikeRepository;
import ian.insta_clone.repository.PostRepository;
import ian.insta_clone.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

  private final PostRepository postRepository;
  private final UserRepository userRepository;
  private final LikeRepository likeRepository;
  private final StorageService storageService;

  public PostService(
      PostRepository postRepository,
      UserRepository userRepository,
      LikeRepository likeRepository,
      StorageService storageService) {
    this.postRepository = postRepository;
    this.userRepository = userRepository;
    this.likeRepository = likeRepository;
    this.storageService = storageService;
  }

  @Transactional
  public PostResponse createPost(Long userId, CreatePostRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    Post post = new Post();
    post.setUser(user);
    post.setImageUrl(storageService.getPublicUrl(request.imageKey()));
    post.setCaption(request.caption());
    post = postRepository.save(post);

    userRepository.adjustPostCount(userId, 1);

    return PostResponse.from(post, false);
  }

  @Transactional(readOnly = true)
  public PostResponse getPost(Long postId, Long currentUserId) {
    Post post = postRepository.findByIdWithUser(postId);
    if (post == null) {
      throw new ResourceNotFoundException("Post not found");
    }

    boolean liked =
        currentUserId != null && likeRepository.existsByPostIdAndUserId(postId, currentUserId);

    return PostResponse.from(post, liked);
  }

  @Transactional
  public void deletePost(Long postId, Long userId) {
    Post post = postRepository.findByIdWithUser(postId);
    if (post == null) {
      throw new ResourceNotFoundException("Post not found");
    }

    if (!post.getUser().getId().equals(userId)) {
      throw new UnauthorizedException("Not authorized to delete this post");
    }

    postRepository.delete(post);
    userRepository.adjustPostCount(userId, -1);
  }

  @Transactional(readOnly = true)
  public Page<PostResponse> getFeed(Pageable pageable, Long currentUserId) {
    return postRepository
        .findAllWithUser(pageable)
        .map(
            post -> {
              boolean liked =
                  currentUserId != null
                      && likeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
              return PostResponse.from(post, liked);
            });
  }

  @Transactional(readOnly = true)
  public Page<PostResponse> getUserPosts(Long userId, Pageable pageable, Long currentUserId) {
    return postRepository
        .findByUserIdWithUser(userId, pageable)
        .map(
            post -> {
              boolean liked =
                  currentUserId != null
                      && likeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
              return PostResponse.from(post, liked);
            });
  }
}
