package volodea.fruitful.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import volodea.fruitful.entity.HabitCheckIn;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface HabitCheckInRepository extends JpaRepository<HabitCheckIn, Long> {

    @Modifying
    @Query("delete from HabitCheckIn c where c.habit.id = :habitId and c.checkDate = :date")
    void deleteByHabitIdAndDate(@Param("habitId") Long habitId, @Param("date") LocalDate date);

    // One query for all habits in the list: no N+1
    @Query("select c.habit.id as habitId, c.checkDate as checkDate " +
            "from HabitCheckIn c where c.habit.id in :habitIds")
    List<CheckInDate> findDatesByHabitIdIn(@Param("habitIds") Collection<Long> habitIds);

    // Single habit (used by update)
    @Query("select c.checkDate from HabitCheckIn c where c.habit.id = :habitId")
    List<LocalDate> findDatesByHabitId(@Param("habitId") Long habitId);

    @Modifying
    @Query(value = "insert into habit_check_ins (habit_id, check_date) " +
            "values (:habitId, :date) on conflict (habit_id, check_date) do nothing",
            nativeQuery = true)
    void insertIfAbsent(@Param("habitId") Long habitId, @Param("date") LocalDate date);

    List<HabitCheckIn> findByHabit_IdInAndCheckDateBetween(
            Collection<Long> habitIds, LocalDate from, LocalDate to);

    interface CheckInDate {
        Long getHabitId();
        LocalDate getCheckDate();
    }
}
