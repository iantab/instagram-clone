package ian.insta_clone.dto.response;

import ian.insta_clone.entity.Comment;
import java.time.Instant;

public record CommentResponse(
    Long id, Long postId, Long userId, String username, String text, Instant createdAt) {
  public static CommentResponse from(Comment comment) {
    return new CommentResponse(
        comment.getId(),
        comment.getPost().getId(),
        comment.getUser().getId(),
        comment.getUser().getUsername(),
        comment.getText(),
        comment.getCreatedAt());
  }
}
