package ian.insta_clone.dto.response;

import ian.insta_clone.entity.Post;
import java.time.Instant;

public record PostResponse(
    Long id,
    Long userId,
    String username,
    String userProfilePicUrl,
    String imageUrl,
    String caption,
    int likeCount,
    int commentCount,
    boolean likedByCurrentUser,
    Instant createdAt) {
  public static PostResponse from(Post post, boolean likedByCurrentUser) {
    return new PostResponse(
        post.getId(),
        post.getUser().getId(),
        post.getUser().getUsername(),
        post.getUser().getProfilePicUrl(),
        post.getImageUrl(),
        post.getCaption(),
        post.getLikeCount(),
        post.getCommentCount(),
        likedByCurrentUser,
        post.getCreatedAt());
  }
}
