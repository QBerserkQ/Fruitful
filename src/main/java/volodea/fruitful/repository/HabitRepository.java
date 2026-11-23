package volodea.fruitful.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import volodea.fruitful.entity.Habit;

import java.util.List;
import java.util.Optional;

public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findAllByUser_IdAndArchivedAtIsNullOrderByCreatedAtAsc(Long userId);

    Optional<Habit> findByIdAndUser_IdAndArchivedAtIsNull(Long id, Long userId);
}
