package ian.insta_clone.dto.request;

import ian.insta_clone.validation.NoHtml;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 50) @NoHtml String displayName,
    @Size(max = 300) @NoHtml String bio,
    String profilePicUrl) {}
