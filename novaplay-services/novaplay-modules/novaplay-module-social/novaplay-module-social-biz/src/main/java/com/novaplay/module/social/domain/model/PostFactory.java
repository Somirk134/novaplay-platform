package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.Visibility;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import java.util.List;

public final class PostFactory {
    private PostFactory() {}

    public static Post create(Long authorId, String content, String visibility,
                              Long gameId, Long companionId, Long studioId,
                              List<PostMedia> media, List<Long> topicIds, boolean submitAudit) {
        Post post = Post.createDraft(authorId, ContentBody.of(content),
                visibility == null ? Visibility.PUBLIC : Visibility.from(visibility),
                PostRelation.of(gameId, companionId, studioId));
        post.attachMedia(media);
        post.bindTopics(topicIds);
        if (submitAudit) {
            post.submitAudit();
        }
        return post;
    }
}
