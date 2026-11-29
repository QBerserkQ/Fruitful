package volodea.fruitful.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import volodea.fruitful.dto.habits.*;
import volodea.fruitful.entity.Habit;
import volodea.fruitful.entity.Post;
import volodea.fruitful.entity.User;
import volodea.fruitful.exception.HabitNotFoundException;
import volodea.fruitful.exception.ResponseStatusException;
import volodea.fruitful.repository.HabitCheckInRepository;
import volodea.fruitful.repository.HabitRepository;
import volodea.fruitful.repository.PostRepository;
import volodea.fruitful.repository.UserRepository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitCheckInRepository habitCheckInRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    @Transactional
    public HabitResponse createHabit(Long userId, CreateHabitRequest request) {
        User user = userRepository.getReferenceById(userId);
        Post post = null;
        if (request.sourcePostId() != null) {
            post = postRepository.findById(request.sourcePostId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Post not found"));
        }

        Habit habit = habitRepository.save(
                Habit.builder()
                .user(user)
                .title(request.title().trim())
                .description(request.description() != null ? request.description().trim() : null)
                .sourcePost(post)
                .build()
        );

        return toResponse(habit, Set.of(), LocalDate.now(ZoneOffset.UTC));
    }

    @Transactional(readOnly = true)
    public List<HabitResponse> listHabits(Long userId, LocalDate today) {
        List<Habit> habits = habitRepository
                .findAllByUser_IdAndArchivedAtIsNullOrderByCreatedAtAsc(userId);
        if (habits.isEmpty()) {
            return List.of();
        }

        List<Long> ids = habits.stream().map(Habit::getId).toList();
        Map<Long, Set<LocalDate>> datesByHabit = habitCheckInRepository.findDatesByHabitIdIn(ids).stream()
                .collect(Collectors.groupingBy(
                        HabitCheckInRepository.CheckInDate::getHabitId
                        , Collectors.mapping(HabitCheckInRepository.CheckInDate::getCheckDate
                                , Collectors.toSet())));

        return habits.stream()
                .map(h -> toResponse(h, datesByHabit.getOrDefault(h.getId(), Set.of()), today))
                .toList();
    }

    @Transactional
    public HabitResponse updateHabit(Long userId, Long habitId, UpdateHabitRequest request, LocalDate today) {
        Habit habit = getOwnedActiveHabit(userId, habitId);

        if(request.title() != null && !request.title().isBlank()) {
            habit.setTitle(request.title().trim());
        }
        if(request.description() != null) {
            habit.setDescription(request.description().trim());
        }

        Set<LocalDate> dates = new HashSet<>(habitCheckInRepository.findDatesByHabitId(habitId));
        return toResponse(habit, dates, today);
    }

    @Transactional
    public void archiveHabit(Long userId, Long habitId) {
        Habit habit = getOwnedActiveHabit(userId, habitId);
        habit.setArchivedAt(OffsetDateTime.now());
    }

    @Transactional
    public void checkInHabit(Long userId, Long habitId, LocalDate date) {
        getOwnedActiveHabit(userId, habitId);

        if(date.isAfter(LocalDate.now(ZoneOffset.UTC).plusDays(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date can not be in the future");
        }

        habitCheckInRepository.insertIfAbsent(habitId, date);
    }

    @Transactional
    public void undoCheckInHabit(Long userId, Long habitId, LocalDate date) {
        getOwnedActiveHabit(userId, habitId);
        habitCheckInRepository.deleteByHabitIdAndDate(habitId, date);
    }

    @Transactional
    public void pinHabit(Long userId, Long habitId, Integer position) {
        Habit habit = habitRepository.findByIdAndUser_IdAndArchivedAtIsNull(habitId, userId)
                .orElseThrow(() -> new HabitNotFoundException("Habit not found :("));

        Short newPosition = position == null ? null : position.shortValue();

        if(Objects.equals(habit.getPinPosition(), newPosition)) {
            return;
        }

        if (newPosition != null) {
            habitRepository.clearPin(userId, newPosition);
        }
        habit.setPinPosition(newPosition);
    }

    @Transactional(readOnly = true)
    public PinnedHabitsResponse getPinnedHabits(Long userId, YearMonth month) {
        List<Habit> habits = habitRepository
                .findByUser_IdAndPinPositionIsNotNullAndArchivedAtIsNullOrderByPinPosition(userId);

        Map<Long, List<Integer>> daysByHabit = new HashMap<>();
        if (!habits.isEmpty()) {
            List<Long> ids = habits.stream().map(Habit::getId).toList();
            habitCheckInRepository
                    .findByHabit_IdInAndCheckDateBetween(ids, month.atDay(1), month.atEndOfMonth())
                    .forEach(c -> daysByHabit
                            .computeIfAbsent(c.getHabit().getId(), k -> new ArrayList<>())
                            .add(c.getCheckDate().getDayOfMonth()));
        }

        List<PinnedHabitResponse> result = habits.stream()
                .map(h -> new PinnedHabitResponse(
                        h.getId(),
                        h.getTitle(),
                        h.getPinPosition(),
                        daysByHabit.getOrDefault(h.getId(), List.of()).stream().sorted().toList()))
                .toList();

        return new PinnedHabitsResponse(month.toString(), month.lengthOfMonth(), result);
    }

    private Habit getOwnedActiveHabit(Long userId, Long habitId) {
        return habitRepository.findByIdAndUser_IdAndArchivedAtIsNull(habitId, userId)
                .orElseThrow(() -> new HabitNotFoundException("Habit with id: " + habitId + " not found"));
    }

    private HabitResponse toResponse(Habit habit, Set<LocalDate> dates, LocalDate today) {
        return new HabitResponse(
                habit.getId()
                , habit.getTitle()
                , habit.getDescription()
                , habit.getSourcePost() != null ? habit.getSourcePost().getId() : null
                , dates.contains(today)
                , currentStreak(dates, today)
                , longestStreak(dates)
                , habit.getCreatedAt()
                , habit.getPinPosition() == null ? null : habit.getPinPosition().intValue()
        );
    }

    static int currentStreak(Set<LocalDate> dates, LocalDate today) {
        LocalDate day = dates.contains(today) ? today : today.minusDays(1);
        int count = 0;
        while (dates.contains(day)) {
            count++;
            day = day.minusDays(1);
        }
        return count;
    }

    static int longestStreak(Set<LocalDate> dates) {
        if (dates.isEmpty()) {
            return 0;
        }

        List<LocalDate> sorted = dates.stream().sorted().toList();
        int longestStreak = 1;
        int run = 1;

        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i-1).plusDays(1).equals(sorted.get(i))) {
                run++;
            } else {
                run = 1;
            }
            longestStreak = Math.max(longestStreak, run);
        }
        return longestStreak;
    }
}
