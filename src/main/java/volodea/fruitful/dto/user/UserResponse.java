package volodea.fruitful.dto.user;

import volodea.fruitful.entity.Role;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role
) {
}
