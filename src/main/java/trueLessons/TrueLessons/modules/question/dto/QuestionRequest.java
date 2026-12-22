package trueLessons.TrueLessons.modules.question.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import trueLessons.TrueLessons.modules.question.Question;

public record QuestionRequest(
        @NotNull Long quizId,
        @NotBlank @Size(max = 2000) String text,
        @NotNull Question.Type type
) {}