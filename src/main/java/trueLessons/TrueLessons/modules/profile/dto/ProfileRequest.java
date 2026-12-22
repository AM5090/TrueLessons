package trueLessons.TrueLessons.modules.profile.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
        @NotNull Long userId,
        @Size(max = 2000) String bio,
        @Size(max = 500) String avatarUrl
) {}