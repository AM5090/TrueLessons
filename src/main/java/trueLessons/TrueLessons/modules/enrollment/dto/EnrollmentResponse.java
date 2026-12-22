package trueLessons.TrueLessons.modules.enrollment.dto;

import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        Long userId,
        String userName,
        Long courseId,
        String courseTitle,
        LocalDate enrollDate,
        String status
) {}