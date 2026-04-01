package ian.insta_clone.service;

import ian.insta_clone.entity.Follow;
import ian.insta_clone.entity.User;
import ian.insta_clone.repository.FollowRepository;
import ian.insta_clone.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FollowService {

  private final FollowRepository followRepository;
  private final UserRepository userRepository;

  public FollowService(FollowRepository followRepository, UserRepository userRepository) {
    this.followRepository = followRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public void follow(Long followerId, Long followingId) {
    if (followerId.equals(followingId)) {
      throw new IllegalArgumentException("Cannot follow yourself");
    }
    if (followRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
      return;
    }

    User follower = new User();
    follower.setId(followerId);
    User following = new User();
    following.setId(followingId);

    Follow follow = new Follow();
    follow.setFollower(follower);
    follow.setFollowing(following);
    followRepository.save(follow);

    userRepository.adjustFollowingCount(followerId, 1);
    userRepository.adjustFollowerCount(followingId, 1);
  }

  @Transactional
  public void unfollow(Long followerId, Long followingId) {
    followRepository
        .findByFollowerIdAndFollowingId(followerId, followingId)
        .ifPresent(
            follow -> {
              followRepository.delete(follow);
              userRepository.adjustFollowingCount(followerId, -1);
              userRepository.adjustFollowerCount(followingId, -1);
            });
  }
}
