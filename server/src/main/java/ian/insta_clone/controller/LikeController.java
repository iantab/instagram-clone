package ian.insta_clone.controller;

import ian.insta_clone.security.UserPrincipal;
import ian.insta_clone.service.LikeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/posts/{postId}/likes")
public class LikeController {

  private final LikeService likeService;

  public LikeController(LikeService likeService) {
    this.likeService = likeService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void likePost(
      @PathVariable Long postId, @AuthenticationPrincipal UserPrincipal principal) {
    likeService.likePost(postId, principal.getId());
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unlikePost(
      @PathVariable Long postId, @AuthenticationPrincipal UserPrincipal principal) {
    likeService.unlikePost(postId, principal.getId());
  }
}
