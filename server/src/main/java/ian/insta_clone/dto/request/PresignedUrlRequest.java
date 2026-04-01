package ian.insta_clone.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PresignedUrlRequest(@NotBlank String contentType) {}
