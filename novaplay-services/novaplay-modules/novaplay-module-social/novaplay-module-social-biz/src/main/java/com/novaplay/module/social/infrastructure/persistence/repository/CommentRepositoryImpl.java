package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.CommentRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostCommentDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostCommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class CommentRepositoryImpl implements CommentRepository {
    private final SocialPostCommentMapper mapper;

    @Override public Optional<Comment> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toComment(mapper.selectById(id)));
    }
    @Override public List<Comment> findByPost(Long postId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialPostCommentDO.class)
                .eq(SocialPostCommentDO::getPostId, postId).eq(SocialPostCommentDO::getDeleted, 0)
                .orderByAsc(SocialPostCommentDO::getCreateTime).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toComment).toList();
    }
    @Override public long countByPost(Long postId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostCommentDO.class)
                .eq(SocialPostCommentDO::getPostId, postId).eq(SocialPostCommentDO::getDeleted, 0));
    }
    @Override public long countAll() {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostCommentDO.class).eq(SocialPostCommentDO::getDeleted, 0));
    }
    @Override public Comment save(Comment comment) {
        SocialPostCommentDO row = SocialPersistenceConverter.toCommentDO(comment);
        mapper.insert(row);
        return SocialPersistenceConverter.toComment(row);
    }
    @Override public void update(Comment comment) { mapper.updateById(SocialPersistenceConverter.toCommentDO(comment)); }

}
