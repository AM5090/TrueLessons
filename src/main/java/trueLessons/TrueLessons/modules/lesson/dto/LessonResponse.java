package trueLessons.TrueLessons.modules.lesson.dto;

public record LessonResponse(
        Long id,
        Long moduleId,
        String title,
        String content,
        String videoUrl
) {}