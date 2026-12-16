package volodea.fruitful.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import volodea.fruitful.exception.SelfFollowException;
import volodea.fruitful.exception.UserNotFoundException;
import volodea.fruitful.repository.FollowRepository;
import volodea.fruitful.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowServiceTest {

    @Mock
    private FollowRepository followRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FollowService followService;

    @Test
    void followSavesWhenUserExists() {
        when(userRepository.existsById(2L)).thenReturn(true);

        followService.follow(1L, 2L);

        verify(followRepository).follow(1L, 2L);
    }

    @Test
    void followYourselfThrows() {
        assertThrows(SelfFollowException.class, () -> followService.follow(1L, 1L));

        verifyNoInteractions(followRepository, userRepository);
    }

    @Test
    void followMissingUserThrows() {
        when(userRepository.existsById(2L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> followService.follow(1L, 2L));

        verifyNoInteractions(followRepository);
    }

    @Test
    void unfollowDelegatesToRepository() {
        followService.unfollow(1L, 2L);

        verify(followRepository).unfollow(1L, 2L);
    }
}