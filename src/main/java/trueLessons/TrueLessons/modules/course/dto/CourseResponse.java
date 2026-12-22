package trueLessons.TrueLessons.modules.course.dto;

import java.time.LocalDate;

public record CourseResponse(
        Long id,
        String title,
        String description,
        Integer duration,
        LocalDate startDate,
        Long teacherId,
        String teacherName,
        Long categoryId,
        String categoryName
) {}