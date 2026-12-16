package volodea.fruitful.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import volodea.fruitful.TestcontainersConfig;
import volodea.fruitful.entity.FollowId;
import volodea.fruitful.entity.Role;
import volodea.fruitful.entity.User;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class FollowRepositoryTest {

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;

    private Long alice;
    private Long bob;

    @BeforeEach
    void setUp() {
        alice = createUser("alice_follow");
        bob = createUser("bob_follow");
    }

    @Test
    void followingTwiceCreatesOneRow() {
        assertEquals(1, followRepository.follow(alice, bob));
        assertEquals(0, followRepository.follow(alice, bob));

        assertTrue(followRepository.existsById(new FollowId(alice, bob)));
        assertEquals(1, followRepository.countById_FolloweeId(bob));
        assertEquals(1, followRepository.countById_FollowerId(alice));
        assertEquals(0, followRepository.countById_FolloweeId(alice));
    }

    @Test
    void unfollowRemovesRow() {
        followRepository.follow(alice, bob);

        assertEquals(1, followRepository.unfollow(alice, bob));
        assertEquals(0, followRepository.unfollow(alice, bob));
        assertEquals(0, followRepository.countById_FolloweeId(bob));
    }

    @Test
    void cannotFollowYourself() {
        assertThrows(DataIntegrityViolationException.class,
                () -> followRepository.follow(alice, alice));
    }

    private Long createUser(String username) {
        User user = User.builder()
                .username(username)
                .email(username + "@test.com")
                .passwordHash("hash")
                .role(Role.USER)
                .build();
        return userRepository.saveAndFlush(user).getId();
    }
}