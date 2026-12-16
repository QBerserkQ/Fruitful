package volodea.fruitful.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import volodea.fruitful.entity.Follow;
import volodea.fruitful.entity.FollowId;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {
    long countById_FolloweeId(Long followeeId);

    long countById_FollowerId(Long followerId);

    @Modifying
    @Query(value = """
            INSERT INTO follows (follower_id, followee_id)
            VALUES (:followerId, :followeeId)
            ON CONFLICT (follower_id, followee_id) DO NOTHING
           """, nativeQuery = true)
    int follow(@Param("followerId") Long followerId,
               @Param("followeeId") Long followeeId);

    @Modifying
    @Query("""
           DELETE FROM Follow f
           WHERE f.id.followerId = :followerId
           AND f.id.followeeId = :followeeId
           """)
    int unfollow(@Param("followerId") Long followerId,
                 @Param("followeeId") Long followeeId);
}
