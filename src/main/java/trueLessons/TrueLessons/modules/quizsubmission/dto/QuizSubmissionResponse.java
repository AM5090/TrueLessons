package trueLessons.TrueLessons.modules.quizsubmission.dto;

import java.time.LocalDateTime;

public record QuizSubmissionResponse(
        Long id,
        Long quizId,
        Long studentId,
        String studentName,
        Integer score,
        LocalDateTime takenAt
) {}