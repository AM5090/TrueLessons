package trueLessons.TrueLessons.modules.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CourseRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 5000) String description,
        @PositiveOrZero Integer duration,
        LocalDate startDate,
        @NotNull Long teacherId,
        Long categoryId,
        Set<Long> tagIds
) {}