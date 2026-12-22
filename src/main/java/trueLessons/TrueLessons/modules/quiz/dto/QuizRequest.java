package trueLessons.TrueLessons.modules.quiz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record QuizRequest(
        @NotNull Long moduleId,
        @NotBlank @Size(max = 200) String title,
        @Positive Integer timeLimit
) {}