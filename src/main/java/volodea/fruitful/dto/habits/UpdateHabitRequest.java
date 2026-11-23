package volodea.fruitful.dto.habits;


import jakarta.validation.constraints.Size;

public record UpdateHabitRequest(
        @Size(min = 1, max = 100) String title,
        @Size(max = 500) String description
) {}
