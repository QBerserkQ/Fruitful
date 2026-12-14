package volodea.fruitful.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import volodea.fruitful.dto.PageResponse;
import volodea.fruitful.dto.post.CreatePostRequest;
import volodea.fruitful.dto.post.PostResponse;
import volodea.fruitful.dto.user.UserSummaryResponse;
import volodea.fruitful.entity.Post;
import volodea.fruitful.entity.User;
import volodea.fruitful.exception.ForbiddenException;
import volodea.fruitful.exception.NotFoundException;
import volodea.fruitful.exception.UserNotFoundException;
import volodea.fruitful.image.ImageValidator;
import volodea.fruitful.image.ValidatedImage;
import volodea.fruitful.repository.PostRepository;
import volodea.fruitful.repository.UserRepository;
import volodea.fruitful.storage.StorageException;
import volodea.fruitful.storage.StorageService;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ImageValidator imageValidator;
    private final StorageService storageService;

    @Transactional
    public PostResponse createPost(Long authorId, CreatePostRequest request) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + authorId));

        Post post = Post.builder()
                .author(author)
                .content(request.content().trim())
                .build();

        return toPostResponse(postRepository.save(post));
    }

    private PostResponse toPostResponse(Post post) {
        String imageUrl = post.getImageKey() == null
                ? null
                : "/api/images/" + post.getImageKey();
        return new PostResponse(
                post.getId(), post.getContent()
                , post.getCreatedAt()
                , new UserSummaryResponse(post.getAuthor().getId(), post.getAuthor().getUsername())
                , imageUrl
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getFeed(int page, int size) {
       Pageable pageable = toPageable(page, size);

        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);

        return PageResponse.from(posts.map(this::toPostResponse));
    }

    private PageResponse<PostResponse> getPostsByAuthor(Long authorId, int page, int size) {
        Pageable pageable = toPageable(page, size);

        Page<Post> posts = postRepository.findByAuthor_IdOrderByCreatedAtDescIdDesc(authorId, pageable);

        return PageResponse.from(posts.map(this::toPostResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getMyPosts(Long authorId, int page, int size) {
        return getPostsByAuthor(authorId, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> getUserPosts(Long authorId, int page, int size) {
        if (!userRepository.existsById(authorId)) {
            throw new UserNotFoundException("User not found");
        }
        return getPostsByAuthor(authorId, page, size);
    }

    private Pageable toPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 20);

        return PageRequest.of(safePage, safeSize);
    }

    @Transactional
    public PostResponse setImage(Long postId, Long userId, MultipartFile file) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Post not found " + postId));
        if(!post.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("");
        }

        ValidatedImage img = imageValidator.validate(file);
        String newKey = storageService.store(new ByteArrayInputStream(img.bytes()), img.extension());
        String oldKey = post.getImageKey();
        post.setImageKey(newKey);
        if (oldKey != null) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    try {
                        storageService.delete(oldKey);
                    } catch (StorageException e) {
                        log.warn("Could not delete old image {}", oldKey, e);
                    }
                }
            });
        }

        return toPostResponse(post);
    }
}
