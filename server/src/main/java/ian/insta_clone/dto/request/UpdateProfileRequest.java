package ian.insta_clone.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 50) String displayName, @Size(max = 300) String bio, String profilePicUrl) {}
