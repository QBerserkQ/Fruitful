package volodea.fruitful.entity;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record FollowId(Long followerId, Long followeeId) implements Serializable {
}
