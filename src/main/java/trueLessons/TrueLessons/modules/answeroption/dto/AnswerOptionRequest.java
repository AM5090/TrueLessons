package trueLessons.TrueLessons.modules.answeroption.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnswerOptionRequest(
        @NotNull Long questionId,
        @NotBlank @Size(max = 1000) String text,
        @NotNull Boolean isCorrect
) {}