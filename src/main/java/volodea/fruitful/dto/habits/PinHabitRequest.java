package volodea.fruitful.dto.habits;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PinHabitRequest(
        @Min(1) @Max(2) Integer position
) {
}
