package trueLessons.TrueLessons.modules.answeroption.dto;

public record AnswerOptionResponse(
        Long id,
        Long questionId,
        String text,
        Boolean isCorrect
) {}