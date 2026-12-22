package trueLessons.TrueLessons.modules.module.dto;

public record ModuleResponse(
        Long id,
        Long courseId,
        String title,
        Integer orderIndex,
        String description
) {}