package volodea.fruitful.dto.habits;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateHabitRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 500) String description,
        Long sourcePostId
) {}
