package volodea.fruitful.dto.user;

public record ProfileResponse(
        Long id,
        String username,
        long followersCount,
        long followingCount,
        boolean followedByMe
) {}