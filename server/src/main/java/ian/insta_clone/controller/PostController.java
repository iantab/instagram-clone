package ian.insta_clone.controller;

import ian.insta_clone.dto.request.CreatePostRequest;
import ian.insta_clone.dto.response.PostResponse;
import ian.insta_clone.security.UserPrincipal;
import ian.insta_clone.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class PostController {

  private final PostService postService;

  public PostController(PostService postService) {
    this.postService = postService;
  }

  @PostMapping("/posts")
  @ResponseStatus(HttpStatus.CREATED)
  public PostResponse createPost(
      @AuthenticationPrincipal UserPrincipal principal,
      @Valid @RequestBody CreatePostRequest request) {
    return postService.createPost(principal.getId(), request);
  }

  @GetMapping("/posts/{postId}")
  public PostResponse getPost(
      @PathVariable Long postId, @AuthenticationPrincipal UserPrincipal principal) {
    Long currentUserId = principal != null ? principal.getId() : null;
    return postService.getPost(postId, currentUserId);
  }

  @DeleteMapping("/posts/{postId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deletePost(
      @PathVariable Long postId, @AuthenticationPrincipal UserPrincipal principal) {
    postService.deletePost(postId, principal.getId());
  }

  @GetMapping("/users/{userId}/posts")
  public Page<PostResponse> getUserPosts(
      @PathVariable Long userId,
      Pageable pageable,
      @AuthenticationPrincipal UserPrincipal principal) {
    Long currentUserId = principal != null ? principal.getId() : null;
    return postService.getUserPosts(userId, pageable, currentUserId);
  }

  @GetMapping("/feed")
  public Page<PostResponse> getFeed(
      Pageable pageable, @AuthenticationPrincipal UserPrincipal principal) {
    Long currentUserId = principal != null ? principal.getId() : null;
    return postService.getFeed(pageable, currentUserId);
  }
}
