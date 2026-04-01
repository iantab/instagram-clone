package ian.insta_clone.service;

import ian.insta_clone.dto.request.CreateCommentRequest;
import ian.insta_clone.dto.response.CommentResponse;
import ian.insta_clone.entity.Comment;
import ian.insta_clone.entity.Post;
import ian.insta_clone.entity.User;
import ian.insta_clone.exception.ResourceNotFoundException;
import ian.insta_clone.exception.UnauthorizedException;
import ian.insta_clone.repository.CommentRepository;
import ian.insta_clone.repository.PostRepository;
import ian.insta_clone.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

  private final CommentRepository commentRepository;
  private final PostRepository postRepository;
  private final UserRepository userRepository;

  public CommentService(
      CommentRepository commentRepository,
      PostRepository postRepository,
      UserRepository userRepository) {
    this.commentRepository = commentRepository;
    this.postRepository = postRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public CommentResponse addComment(Long postId, Long userId, CreateCommentRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    Post post =
        postRepository
            .findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

    Comment comment = new Comment();
    comment.setPost(post);
    comment.setUser(user);
    comment.setText(request.text());
    comment = commentRepository.save(comment);

    postRepository.adjustCommentCount(postId, 1);

    return CommentResponse.from(comment);
  }

  @Transactional(readOnly = true)
  public Page<CommentResponse> getComments(Long postId, Pageable pageable) {
    return commentRepository.findByPostIdWithUser(postId, pageable).map(CommentResponse::from);
  }

  @Transactional
  public void deleteComment(Long commentId, Long userId) {
    Comment comment =
        commentRepository
            .findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

    if (!comment.getUser().getId().equals(userId)) {
      throw new UnauthorizedException("Not authorized to delete this comment");
    }

    Long postId = comment.getPost().getId();
    commentRepository.delete(comment);
    postRepository.adjustCommentCount(postId, -1);
  }
}
