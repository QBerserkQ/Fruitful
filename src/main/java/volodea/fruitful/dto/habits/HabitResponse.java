package volodea.fruitful.dto.habits;

import java.time.OffsetDateTime;

public record HabitResponse(
        Long id,
        String title,
        String description,
        Long sourcePostId,
        boolean checkedInToday,
        int currentStreak,
        int longestStreak,
        OffsetDateTime createdAt,
        Integer pinPosition
) {}