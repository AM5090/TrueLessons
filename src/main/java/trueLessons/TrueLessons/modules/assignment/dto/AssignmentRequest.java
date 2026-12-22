package trueLessons.TrueLessons.modules.assignment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AssignmentRequest(
        @NotNull Long lessonId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        LocalDate dueDate,
        @Positive Integer maxScore
) {}