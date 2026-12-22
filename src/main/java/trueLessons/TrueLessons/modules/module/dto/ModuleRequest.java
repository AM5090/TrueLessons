package trueLessons.TrueLessons.modules.module.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModuleRequest(
        @NotNull Long courseId,
        @NotBlank @Size(max = 200) String title,
        Integer orderIndex,
        @Size(max = 2000) String description
) {}