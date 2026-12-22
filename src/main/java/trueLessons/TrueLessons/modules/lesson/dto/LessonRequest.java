package trueLessons.TrueLessons.modules.lesson.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotNull Long moduleId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 10000) String content,
        @Size(max = 500) String videoUrl
) {}