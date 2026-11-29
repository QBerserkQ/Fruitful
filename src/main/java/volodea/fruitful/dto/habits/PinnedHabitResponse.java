package volodea.fruitful.dto.habits;

import java.util.List;

public record PinnedHabitResponse(
        Long id,
        String title,
        int position,
        List<Integer> checkedDays
) {
}
