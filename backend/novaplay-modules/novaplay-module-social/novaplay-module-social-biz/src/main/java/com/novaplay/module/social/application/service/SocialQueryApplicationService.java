package com.novaplay.module.social.application.service;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.assembler.SocialAssembler;
import com.novaplay.module.social.domain.enums.FeedType;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.PostDomainService;
import com.novaplay.module.social.domain.service.TopicDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialQueryApplicationService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final FavoriteRepository favoriteRepository;
    private final FollowRepository followRepository;
    private final TopicRepository topicRepository;
    private final TopicRelationRepository topicRelationRepository;
    private final PostDomainService postDomainService;
    private final TopicDomainService topicDomainService;
    private final FeedApplicationService feedApplicationService;
    private final SocialCacheGateway cacheGateway;

    public PostDTO getPost(GetPostQuery query) {
        return cacheGateway.getPost(query.getPostId()).orElseGet(() -> {
            PostDTO dto = SocialAssembler.toPostDTO(postDomainService.require(query.getPostId()));
            cacheGateway.putPost(query.getPostId(), dto);
            return dto;
        });
    }

    public PageResult<PostSummaryDTO> listPosts(ListPostsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Post> posts;
        long total;
        if (query.getAuthorId() != null) {
            posts = postRepository.findByAuthor(query.getAuthorId(), query.getStatus(), offset, size);
            total = postRepository.countByAuthor(query.getAuthorId(), query.getStatus());
        } else {
            posts = postRepository.findPublished(query.getTopicId(), query.getVisibility(), offset, size);
            total = postRepository.countPublished(query.getTopicId(), query.getVisibility());
        }
        return PageResult.of(posts.stream().map(SocialAssembler::toSummary).toList(), total, page, size);
    }

    public PageResult<CommentDTO> listComments(ListCommentsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<CommentDTO> cached = cacheGateway.getComments(query.getPostId()).orElse(null);
        if (cached != null && page == 1 && size >= cached.size()) {
            long total = commentRepository.countByPost(query.getPostId());
            return PageResult.of(cached, total, page, size);
        }
        List<Comment> list = commentRepository.findByPost(query.getPostId(), offset, size);
        long total = commentRepository.countByPost(query.getPostId());
        List<CommentDTO> dtos = list.stream().map(SocialAssembler::toCommentDTO).toList();
        if (page == 1) cacheGateway.putComments(query.getPostId(), dtos);
        return PageResult.of(dtos, total, page, size);
    }

    public CursorPageDTO getFeed(GetFeedQuery query) { return feedApplicationService.query(query); }
    public CursorPageDTO followingFeed(GetFeedQuery query) { query.setFeedType(FeedType.FOLLOWING.name()); return getFeed(query); }
    public CursorPageDTO hotFeed(GetFeedQuery query) { query.setFeedType(FeedType.HOT.name()); query.setOwnerId(0L); return getFeed(query); }
    public CursorPageDTO latestFeed(GetFeedQuery query) { query.setFeedType(FeedType.LATEST.name()); query.setOwnerId(0L); return getFeed(query); }
    public CursorPageDTO myFeed(GetFeedQuery query) { query.setFeedType(FeedType.MY.name()); return getFeed(query); }

    public PageResult<PostSummaryDTO> topicPosts(TopicPostsQuery query) {
        ListPostsQuery q = new ListPostsQuery();
        q.setTopicId(query.getTopicId()); q.setPage(query.getPage()); q.setSize(query.getSize());
        return listPosts(q);
    }

    public PageResult<PostSummaryDTO> listFavorites(ListFavoritesQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Favorite> favs = favoriteRepository.findByUser(query.getUserId(), offset, size);
        long total = favoriteRepository.countByUser(query.getUserId());
        List<PostSummaryDTO> list = favs.stream()
                .map(f -> postRepository.findById(f.getPostId()).map(SocialAssembler::toSummary).orElse(null))
                .filter(x -> x != null).toList();
        return PageResult.of(list, total, page, size);
    }

    public PageResult<FollowUserDTO> listFollowers(ListFollowersQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Follow> list = followRepository.findFollowers(query.getFollowType(), query.getTargetId(), offset, size);
        long total = followRepository.countFollowers(query.getFollowType(), query.getTargetId());
        return PageResult.of(list.stream().map(SocialAssembler::toFollowerDTO).toList(), total, page, size);
    }

    public PageResult<FollowTargetDTO> listFollowing(ListFollowingQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Follow> list = followRepository.findFollowing(query.getFollowerId(), query.getFollowType(), offset, size);
        long total = followRepository.countFollowing(query.getFollowerId(), query.getFollowType());
        return PageResult.of(list.stream().map(SocialAssembler::toFollowingDTO).toList(), total, page, size);
    }

    public boolean isFollowing(IsFollowingQuery query) {
        return followRepository.exists(query.getFollowerId(), query.getFollowType(), query.getTargetId());
    }

    public TopicDTO getTopic(GetTopicQuery query) {
        if (query.getTopicId() != null) {
            return cacheGateway.getTopic(query.getTopicId()).orElseGet(() -> {
                TopicDTO dto = SocialAssembler.toTopicDTO(topicDomainService.require(query.getTopicId()));
                cacheGateway.putTopic(query.getTopicId(), dto);
                return dto;
            });
        }
        Topic topic = topicRepository.findByCode(query.getTopicCode()).orElseThrow();
        TopicDTO dto = SocialAssembler.toTopicDTO(topic);
        cacheGateway.putTopic(topic.getId(), dto);
        return dto;
    }

    public List<TopicDTO> listHotTopics(ListHotTopicsQuery query) {
        return cacheGateway.getTopicHot().orElseGet(() -> {
            int limit = query.getLimit() == null ? 20 : query.getLimit();
            List<TopicDTO> list = topicRepository.findHot(limit).stream().map(SocialAssembler::toTopicDTO).toList();
            cacheGateway.putTopicHot(list);
            return list;
        });
    }

    public PageResult<TopicDTO> listTopics(ListTopicsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Topic> list = topicRepository.findByStatus(query.getStatus(), offset, size);
        long total = topicRepository.countByStatus(query.getStatus());
        return PageResult.of(list.stream().map(SocialAssembler::toTopicDTO).toList(), total, page, size);
    }

    public boolean hasLiked(HasLikedQuery query) {
        return likeRepository.existsActive(query.getUserId(), query.getTargetType(), query.getTargetId());
    }

    private int page(Integer p) { return p == null || p < 1 ? 1 : p; }
    private int size(Integer s) { return s == null ? 20 : Math.min(s, 50); }
}
