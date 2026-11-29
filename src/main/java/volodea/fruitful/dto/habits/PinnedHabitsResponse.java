package volodea.fruitful.dto.habits;

import java.util.List;

public record PinnedHabitsResponse(
        String month,
        int daysInMonth,
        List<PinnedHabitResponse> habits
) {
}
