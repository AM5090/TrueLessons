package trueLessons.TrueLessons.modules.quizsubmission.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record QuizSubmissionRequest(
        @NotNull Long quizId,
        @NotNull Long studentId,
        @NotNull Map<String, Long> answers
) {}