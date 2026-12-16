package volodea.fruitful.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import volodea.fruitful.config.security.CustomUserDetails;
import volodea.fruitful.dto.habits.PinnedHabitsResponse;
import volodea.fruitful.dto.user.ChangeUsernameRequest;
import volodea.fruitful.dto.user.ProfileResponse;
import volodea.fruitful.dto.user.UserResponse;
import volodea.fruitful.dto.user.UserSummaryResponse;
import volodea.fruitful.service.HabitService;
import volodea.fruitful.service.UserService;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final HabitService habitService;

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return userService.getCurrentUser(authentication.getName());
    }

    @PutMapping("/me/username")
    public ResponseEntity<Void> usernameChange(Authentication authentication
            , @Valid @RequestBody ChangeUsernameRequest usernameRequest) {
        userService.changeUsername(authentication.getName(), usernameRequest);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<UserSummaryResponse> searchUser(
            @AuthenticationPrincipal CustomUserDetails details
            , @RequestParam String q) {
        return userService.getUsersByUsername(details.getId(), q);
    }

    @GetMapping("/{userId}/habits/pinned")
    public PinnedHabitsResponse getPinnedHabits(
            @PathVariable Long userId,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return habitService.getPinnedHabits(userId, month != null ? month : YearMonth.now());
    }

    @GetMapping("/{profileId}")
    public ProfileResponse getProfile(@PathVariable Long profileId,
                                      @AuthenticationPrincipal CustomUserDetails details) {
        return userService.getProfile(details.getId(), profileId);
    }
}
