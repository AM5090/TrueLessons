package trueLessons.TrueLessons.modules.submission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotNull Long assignmentId,
        @NotNull Long studentId,
        @NotBlank @Size(max = 10000) String content
) {}