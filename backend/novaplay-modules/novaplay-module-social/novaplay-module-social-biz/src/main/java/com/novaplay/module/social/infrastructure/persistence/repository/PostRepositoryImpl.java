package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.enums.PostStatus;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.PostRepository;
import com.novaplay.module.social.domain.repository.TopicRelationRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostDO;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostMediaDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMapper;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepository {
    private final SocialPostMapper postMapper;
    private final SocialPostMediaMapper mediaMapper;
    private final TopicRelationRepository topicRelationRepository;

    @Override public Optional<Post> findById(Long id) {
        SocialPostDO row = postMapper.selectById(id);
        if (row == null) return Optional.empty();
        return Optional.of(load(row));
    }

    @Override public List<Post> findByAuthor(Long authorId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialPostDO.class).eq(SocialPostDO::getAuthorId, authorId).eq(SocialPostDO::getDeleted, 0);
        if (status != null) q.eq(SocialPostDO::getStatus, status);
        q.orderByDesc(SocialPostDO::getPublishedAt, SocialPostDO::getId).last("LIMIT " + offset + "," + limit);
        return postMapper.selectList(q).stream().map(this::load).collect(Collectors.toList());
    }

    @Override public long countByAuthor(Long authorId, String status) {
        var q = Wrappers.lambdaQuery(SocialPostDO.class).eq(SocialPostDO::getAuthorId, authorId).eq(SocialPostDO::getDeleted, 0);
        if (status != null) q.eq(SocialPostDO::getStatus, status);
        return postMapper.selectCount(q);
    }

    @Override public List<Post> findPublished(Long topicId, String visibility, int offset, int limit) {
        if (topicId != null) {
            List<Long> postIds = topicRelationRepository.findPostIdsByTopic(topicId, offset, limit);
            return postIds.stream().map(this::findById).flatMap(Optional::stream)
                    .filter(p -> p.getStatus() == PostStatus.PUBLISHED).collect(Collectors.toList());
        }
        var q = Wrappers.lambdaQuery(SocialPostDO.class)
                .eq(SocialPostDO::getStatus, PostStatus.PUBLISHED.name()).eq(SocialPostDO::getDeleted, 0);
        if (visibility != null) q.eq(SocialPostDO::getVisibility, visibility);
        q.orderByDesc(SocialPostDO::getPublishedAt, SocialPostDO::getId).last("LIMIT " + offset + "," + limit);
        return postMapper.selectList(q).stream().map(this::load).collect(Collectors.toList());
    }

    @Override public long countPublished(Long topicId, String visibility) {
        if (topicId != null) return topicRelationRepository.countPostsByTopic(topicId);
        var q = Wrappers.lambdaQuery(SocialPostDO.class)
                .eq(SocialPostDO::getStatus, PostStatus.PUBLISHED.name()).eq(SocialPostDO::getDeleted, 0);
        if (visibility != null) q.eq(SocialPostDO::getVisibility, visibility);
        return postMapper.selectCount(q);
    }

    @Override public Post save(Post post) {
        SocialPostDO row = SocialPersistenceConverter.toPostDO(post);
        postMapper.insert(row);
        persistChildren(row.getId(), post);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(Post post) {
        postMapper.updateById(SocialPersistenceConverter.toPostDO(post));
        mediaMapper.delete(Wrappers.lambdaQuery(SocialPostMediaDO.class).eq(SocialPostMediaDO::getPostId, post.getId()));
        persistChildren(post.getId(), post);
    }

    private void persistChildren(Long postId, Post post) {
        if (post.getMedia() != null) {
            int i = 0;
            for (PostMedia m : post.getMedia()) {
                SocialPostMediaDO md = SocialPersistenceConverter.toMediaDO(
                        PostMedia.builder().postId(postId).mediaType(m.getMediaType()).ossFileId(m.getOssFileId())
                                .mediaUrl(m.getMediaUrl()).coverUrl(m.getCoverUrl()).width(m.getWidth())
                                .height(m.getHeight()).durationMs(m.getDurationMs()).sortOrder(i++)
                                .auditStatus(m.getAuditStatus()).deleted(false).build());
                mediaMapper.insert(md);
            }
        }
        List<Long> topicIds = post.getTags() == null ? List.of() :
                post.getTags().stream().map(PostTag::getTopicId).toList();
        topicRelationRepository.replaceRelations(postId, topicIds);
    }

    private Post load(SocialPostDO row) {
        List<PostMedia> media = mediaMapper.selectList(Wrappers.lambdaQuery(SocialPostMediaDO.class)
                        .eq(SocialPostMediaDO::getPostId, row.getId()).eq(SocialPostMediaDO::getDeleted, 0)
                        .orderByAsc(SocialPostMediaDO::getSortOrder))
                .stream().map(SocialPersistenceConverter::toMedia).toList();
        List<PostTag> tags = topicRelationRepository.findTopicIdsByPost(row.getId()).stream()
                .map(tid -> PostTag.builder().postId(row.getId()).topicId(tid).deleted(false).build()).toList();
        return SocialPersistenceConverter.toPost(row, media, tags);
    }
}
