package ian.insta_clone.dto.request;

import ian.insta_clone.validation.NoHtml;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
    @NotBlank String imageKey, @Size(max = 2200) @NoHtml String caption) {}
