package volodea.fruitful.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import volodea.fruitful.config.security.CustomUserDetails;
import volodea.fruitful.dto.habits.CreateHabitRequest;
import volodea.fruitful.dto.habits.HabitResponse;
import volodea.fruitful.dto.habits.PinHabitRequest;
import volodea.fruitful.dto.habits.UpdateHabitRequest;
import volodea.fruitful.service.HabitService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/habits")
@RequiredArgsConstructor
public class HabitController {
    private final HabitService habitService;

    @PostMapping
    public ResponseEntity<HabitResponse> createHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CreateHabitRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(habitService.createHabit(principal.getId(), request));
    }

    @GetMapping
    public ResponseEntity<List<HabitResponse>> getAllHabits(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today
    ) {
        return ResponseEntity.ok(habitService.listHabits(principal.getId(), today));
    }

    @PatchMapping("/{habitId}")
    public ResponseEntity<HabitResponse> updateHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long habitId,
            @Valid @RequestBody UpdateHabitRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate today
    ) {
        return ResponseEntity.ok(habitService.updateHabit(principal.getId(), habitId, request, today));
    }

    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> archiveHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long habitId
    ) {
        habitService.archiveHabit(principal.getId(), habitId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{habitId}/check-in/{date}")
    public ResponseEntity<Void> checkInHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long habitId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        habitService.checkInHabit(principal.getId(), habitId, date);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<Void> pinHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id,
            @Valid @RequestBody PinHabitRequest request
    ){
        habitService.pinHabit(principal.getId(), id, request.position());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{habitId}/check-in/{date}")
    public ResponseEntity<Void> undoCheckInHabit(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long habitId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        habitService.undoCheckInHabit(principal.getId(), habitId, date);
        return ResponseEntity.noContent().build();
    }
}
