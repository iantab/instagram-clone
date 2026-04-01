package ian.insta_clone.controller;

import ian.insta_clone.dto.request.CreateCommentRequest;
import ian.insta_clone.dto.response.CommentResponse;
import ian.insta_clone.security.UserPrincipal;
import ian.insta_clone.service.CommentService;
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
@RequestMapping("/api/v1/posts/{postId}/comments")
public class CommentController {

  private final CommentService commentService;

  public CommentController(CommentService commentService) {
    this.commentService = commentService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CommentResponse addComment(
      @PathVariable Long postId,
      @AuthenticationPrincipal UserPrincipal principal,
      @Valid @RequestBody CreateCommentRequest request) {
    return commentService.addComment(postId, principal.getId(), request);
  }

  @GetMapping
  public Page<CommentResponse> getComments(@PathVariable Long postId, Pageable pageable) {
    return commentService.getComments(postId, pageable);
  }

  @DeleteMapping("/{commentId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteComment(
      @PathVariable Long postId,
      @PathVariable Long commentId,
      @AuthenticationPrincipal UserPrincipal principal) {
    commentService.deleteComment(commentId, principal.getId());
  }
}
