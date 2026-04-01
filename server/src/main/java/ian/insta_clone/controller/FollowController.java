package ian.insta_clone.controller;

import ian.insta_clone.security.UserPrincipal;
import ian.insta_clone.service.FollowService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/{userId}/follow")
public class FollowController {

  private final FollowService followService;

  public FollowController(FollowService followService) {
    this.followService = followService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void follow(@PathVariable Long userId, @AuthenticationPrincipal UserPrincipal principal) {
    followService.follow(principal.getId(), userId);
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unfollow(
      @PathVariable Long userId, @AuthenticationPrincipal UserPrincipal principal) {
    followService.unfollow(principal.getId(), userId);
  }
}
