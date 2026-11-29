package volodea.fruitful.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import volodea.fruitful.entity.Habit;
import volodea.fruitful.entity.User;

import java.util.List;
import java.util.Optional;

public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findAllByUser_IdAndArchivedAtIsNullOrderByCreatedAtAsc(Long userId);

    Optional<Habit> findByIdAndUser_IdAndArchivedAtIsNull(Long id, Long userId);

    @Modifying(flushAutomatically = true)
    @Query("update Habit h set h.pinPosition = null " +
            "where h.user.id = :userId and h.pinPosition = :position")
    void clearPin(@Param("userId") Long userId, @Param("position") Short position);

    Long user(User user);

    List<Habit> findByUser_IdAndPinPositionIsNotNullAndArchivedAtIsNullOrderByPinPosition(Long userId);
}
