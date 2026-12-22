package trueLessons.TrueLessons.modules.profile.dto;

public record ProfileResponse(
        Long id,
        Long userId,
        String bio,
        String avatarUrl
) {}