package volodea.fruitful.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import volodea.fruitful.exception.SelfFollowException;
import volodea.fruitful.exception.UserNotFoundException;
import volodea.fruitful.repository.FollowRepository;
import volodea.fruitful.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class FollowService {
    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    @Transactional
    public void follow(Long followerId, Long followeeId) {
        if(followeeId.equals(followerId)) throw new SelfFollowException("Self follow not allowed!");

        if(!userRepository.existsById(followeeId)) {
            throw new UserNotFoundException("User not found: " + followeeId);
        }

        followRepository.follow(followerId, followeeId);
    }

    @Transactional
    public void unfollow(Long followerId, Long followeeId) {
        followRepository.unfollow(followerId, followeeId);
    }
}
