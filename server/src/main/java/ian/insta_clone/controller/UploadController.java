package ian.insta_clone.controller;

import ian.insta_clone.dto.request.PresignedUrlRequest;
import ian.insta_clone.dto.response.PresignedUrlResponse;
import ian.insta_clone.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/uploads")
public class UploadController {

  private final StorageService storageService;

  public UploadController(StorageService storageService) {
    this.storageService = storageService;
  }

  @PostMapping("/presigned-url")
  public PresignedUrlResponse getPresignedUrl(@Valid @RequestBody PresignedUrlRequest request) {
    return storageService.generatePresignedUploadUrl(request.contentType());
  }
}
