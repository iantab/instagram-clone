package ian.insta_clone.service;

import ian.insta_clone.dto.request.UpdateProfileRequest;
import ian.insta_clone.dto.response.UserResponse;
import ian.insta_clone.entity.User;
import ian.insta_clone.exception.ResourceNotFoundException;
import ian.insta_clone.repository.FollowRepository;
import ian.insta_clone.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final FollowRepository followRepository;

  public UserService(UserRepository userRepository, FollowRepository followRepository) {
    this.userRepository = userRepository;
    this.followRepository = followRepository;
  }

  public UserResponse getById(Long userId) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return UserResponse.from(user);
  }

  public UserResponse getByUsername(String username) {
    User user =
        userRepository
            .findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return UserResponse.from(user);
  }

  @Transactional
  public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    if (request.displayName() != null) {
      user.setDisplayName(request.displayName());
    }
    if (request.bio() != null) {
      user.setBio(request.bio());
    }
    if (request.profilePicUrl() != null) {
      user.setProfilePicUrl(request.profilePicUrl());
    }

    user = userRepository.save(user);
    return UserResponse.from(user);
  }

  public Page<UserResponse> getFollowers(Long userId, Pageable pageable) {
    return followRepository
        .findByFollowingIdOrderByCreatedAtDesc(userId, pageable)
        .map(follow -> UserResponse.from(follow.getFollower()));
  }

  public Page<UserResponse> getFollowing(Long userId, Pageable pageable) {
    return followRepository
        .findByFollowerIdOrderByCreatedAtDesc(userId, pageable)
        .map(follow -> UserResponse.from(follow.getFollowing()));
  }
}
