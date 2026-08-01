package com.novaplay.module.social.config;

import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneSocialPersistenceConfiguration {

    @Bean public PostRepository socialPostRepository() {
        return new PostRepository() {
            @Override public Optional<Post> findById(Long id) { return Optional.empty(); }
            @Override public List<Post> findByAuthor(Long authorId, String status, int offset, int limit) { return List.of(); }
            @Override public long countByAuthor(Long authorId, String status) { return 0L; }
            @Override public List<Post> findPublished(Long topicId, String visibility, int offset, int limit) { return List.of(); }
            @Override public long countPublished(Long topicId, String visibility) { return 0L; }
            @Override public Post save(Post post) { return post; }
            @Override public void update(Post post) { }
        };
    }

    @Bean public CommentRepository socialCommentRepository() {
        return new CommentRepository() {
            @Override public Optional<Comment> findById(Long id) { return Optional.empty(); }
            @Override public List<Comment> findByPost(Long postId, int offset, int limit) { return List.of(); }
            @Override public long countByPost(Long postId) { return 0L; }
            @Override public long countAll() { return 0L; }
            @Override public Comment save(Comment comment) { return comment; }
            @Override public void update(Comment comment) { }
        };
    }

    @Bean public LikeRepository socialLikeRepository() {
        return new LikeRepository() {
            @Override public Optional<Like> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId) { return Optional.empty(); }
            @Override public boolean existsActive(Long userId, String targetType, Long targetId) { return false; }
            @Override public Like save(Like like) { return like; }
            @Override public void update(Like like) { }
            @Override public long countByTarget(String targetType, Long targetId) { return 0L; }
            @Override public long countAll() { return 0L; }
        };
    }

    @Bean public FavoriteRepository socialFavoriteRepository() {
        return new FavoriteRepository() {
            @Override public Optional<Favorite> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Favorite> findByUserAndPost(Long userId, Long postId) { return Optional.empty(); }
            @Override public boolean exists(Long userId, Long postId) { return false; }
            @Override public List<Favorite> findByUser(Long userId, int offset, int limit) { return List.of(); }
            @Override public long countByUser(Long userId) { return 0L; }
            @Override public Favorite save(Favorite favorite) { return favorite; }
            @Override public void update(Favorite favorite) { }
        };
    }

    @Bean public FollowRepository socialFollowRepository() {
        return new FollowRepository() {
            @Override public Optional<Follow> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Follow> findPair(Long followerId, String followType, Long targetId) { return Optional.empty(); }
            @Override public boolean exists(Long followerId, String followType, Long targetId) { return false; }
            @Override public List<Follow> findFollowers(String followType, Long targetId, int offset, int limit) { return List.of(); }
            @Override public long countFollowers(String followType, Long targetId) { return 0L; }
            @Override public List<Follow> findFollowing(Long followerId, String followType, int offset, int limit) { return List.of(); }
            @Override public long countFollowing(Long followerId, String followType) { return 0L; }
            @Override public long countAll() { return 0L; }
            @Override public Follow save(Follow follow) { return follow; }
            @Override public void update(Follow follow) { }
        };
    }

    @Bean public TopicRepository socialTopicRepository() {
        return new TopicRepository() {
            @Override public Optional<Topic> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Topic> findByCode(String topicCode) { return Optional.empty(); }
            @Override public boolean existsByCode(String topicCode) { return false; }
            @Override public List<Topic> findHot(int limit) { return List.of(); }
            @Override public List<Topic> findByStatus(String status, int offset, int limit) { return List.of(); }
            @Override public long countByStatus(String status) { return 0L; }
            @Override public Topic save(Topic topic) { return topic; }
            @Override public void update(Topic topic) { }
        };
    }

    @Bean public FeedProjectionRepository socialFeedProjectionRepository() {
        return new FeedProjectionRepository() {
            @Override public Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId) { return Optional.empty(); }
            @Override public List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit) { return List.of(); }
            @Override public FeedItem upsert(FeedItem item) { return item; }
            @Override public void deleteByKey(String feedType, Long ownerId, Long postId) { }
            @Override public void deleteByPost(Long postId) { }
        };
    }

    @Bean public OutboxRepository socialOutboxRepository() {
        return new OutboxRepository() {
            @Override public SocialOutboxEvent save(SocialOutboxEvent event) { return event; }
            @Override public void update(SocialOutboxEvent event) { }
            @Override public List<SocialOutboxEvent> findPending(LocalDateTime before, int limit) { return List.of(); }
        };
    }

    @Bean public TopicRelationRepository socialTopicRelationRepository() {
        return new TopicRelationRepository() {
            @Override public void replaceRelations(Long postId, List<Long> topicIds) { }
            @Override public List<Long> findTopicIdsByPost(Long postId) { return List.of(); }
            @Override public List<Long> findPostIdsByTopic(Long topicId, int offset, int limit) { return List.of(); }
            @Override public long countPostsByTopic(Long topicId) { return 0L; }
        };
    }
}
