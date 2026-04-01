package ian.insta_clone.dto.response;

import ian.insta_clone.entity.User;
import java.time.Instant;

public record UserResponse(
    Long id,
    String username,
    String displayName,
    String bio,
    String profilePicUrl,
    int followerCount,
    int followingCount,
    int postCount,
    Instant createdAt) {
  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getUsername(),
        user.getDisplayName(),
        user.getBio(),
        user.getProfilePicUrl(),
        user.getFollowerCount(),
        user.getFollowingCount(),
        user.getPostCount(),
        user.getCreatedAt());
  }
}
