package trueLessons.TrueLessons.modules.quiz.dto;

public record QuizResponse(
        Long id,
        Long moduleId,
        String title,
        Integer timeLimit
) {}