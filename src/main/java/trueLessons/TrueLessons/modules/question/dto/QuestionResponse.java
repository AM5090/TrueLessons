package trueLessons.TrueLessons.modules.question.dto;

public record QuestionResponse(
        Long id,
        Long quizId,
        String text,
        String type
) {}