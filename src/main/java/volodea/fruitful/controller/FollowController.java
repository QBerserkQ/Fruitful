package volodea.fruitful.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import volodea.fruitful.config.security.CustomUserDetails;
import volodea.fruitful.service.FollowService;

@RestController
@RequestMapping("/api/users/{id}/follow")
@RequiredArgsConstructor
public class FollowController {
    private final FollowService followService;

    @PutMapping
    public ResponseEntity<Void> follow(@PathVariable Long id,
                                       @AuthenticationPrincipal CustomUserDetails principal) {
        followService.follow(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> unfollow(@PathVariable Long id,
                                         @AuthenticationPrincipal CustomUserDetails principal) {
        followService.unfollow(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
