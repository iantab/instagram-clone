package ian.insta_clone.controller;

import ian.insta_clone.dto.request.UpdateProfileRequest;
import ian.insta_clone.dto.response.UserResponse;
import ian.insta_clone.security.UserPrincipal;
import ian.insta_clone.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @GetMapping("/{userId}")
  public UserResponse getUser(@PathVariable Long userId) {
    return userService.getById(userId);
  }

  @GetMapping("/by-username/{username}")
  public UserResponse getUserByUsername(@PathVariable String username) {
    return userService.getByUsername(username);
  }

  @PutMapping("/me")
  public UserResponse updateProfile(
      @AuthenticationPrincipal UserPrincipal principal,
      @Valid @RequestBody UpdateProfileRequest request) {
    return userService.updateProfile(principal.getId(), request);
  }

  @GetMapping("/{userId}/followers")
  public Page<UserResponse> getFollowers(@PathVariable Long userId, Pageable pageable) {
    return userService.getFollowers(userId, pageable);
  }

  @GetMapping("/{userId}/following")
  public Page<UserResponse> getFollowing(@PathVariable Long userId, Pageable pageable) {
    return userService.getFollowing(userId, pageable);
  }
}
