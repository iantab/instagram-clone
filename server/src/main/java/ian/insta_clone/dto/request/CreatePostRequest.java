package ian.insta_clone.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(@NotBlank String imageKey, @Size(max = 2200) String caption) {}
