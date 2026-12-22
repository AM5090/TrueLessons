package trueLessons.TrueLessons.modules.enrollment.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        @NotNull Long userId,
        @NotNull Long courseId
) {}