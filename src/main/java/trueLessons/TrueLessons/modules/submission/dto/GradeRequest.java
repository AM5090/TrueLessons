package trueLessons.TrueLessons.modules.submission.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GradeRequest(
        @NotNull @PositiveOrZero Integer score,
        @Size(max = 2000) String feedback
) {}