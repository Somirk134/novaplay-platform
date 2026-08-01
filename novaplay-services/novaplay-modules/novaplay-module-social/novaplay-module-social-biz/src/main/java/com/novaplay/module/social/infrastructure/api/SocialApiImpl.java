package com.novaplay.module.social.infrastructure.api;

import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialApplicationService;
import com.novaplay.module.social.application.service.TopicApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialApiImpl implements SocialApi {
    private final SocialApplicationService socialApplicationService;
    private final TopicApplicationService topicApplicationService;

    @Override public Long createPost(CreatePostCommand command) { return socialApplicationService.createPost(command); }
    @Override public void updatePost(UpdatePostCommand command) { socialApplicationService.updatePost(command); }
    @Override public void publishPost(PublishPostCommand command) { socialApplicationService.publishPost(command); }
    @Override public void deletePost(DeletePostCommand command) { socialApplicationService.deletePost(command); }
    @Override public void hidePost(HidePostCommand command) { socialApplicationService.hidePost(command); }
    @Override public Long createComment(CreateCommentCommand command) { return socialApplicationService.createComment(command); }
    @Override public void deleteComment(DeleteCommentCommand command) { socialApplicationService.deleteComment(command); }
    @Override public void like(LikeCommand command) { socialApplicationService.like(command); }
    @Override public void unlike(UnlikeCommand command) { socialApplicationService.unlike(command); }
    @Override public void favorite(FavoritePostCommand command) { socialApplicationService.favorite(command); }
    @Override public void cancelFavorite(UnfavoritePostCommand command) { socialApplicationService.cancelFavorite(command); }
    @Override public void follow(FollowCommand command) { socialApplicationService.follow(command); }
    @Override public void unfollow(UnfollowCommand command) { socialApplicationService.unfollow(command); }
    @Override public Long createTopic(CreateTopicCommand command) { return topicApplicationService.create(command); }
    @Override public void updateTopic(UpdateTopicCommand command) { topicApplicationService.update(command); }
    @Override public void enableTopic(EnableTopicCommand command) { topicApplicationService.enable(command); }
    @Override public void disableTopic(DisableTopicCommand command) { topicApplicationService.disable(command); }
    @Override public void onlineTopic(OnlineTopicCommand command) { topicApplicationService.online(command); }
    @Override public void offlineTopic(OfflineTopicCommand command) { topicApplicationService.offline(command); }
    @Override public void markTopicHot(MarkTopicHotCommand command) { topicApplicationService.markHot(command); }
    @Override public Long reportPost(ReportPostCommand command) { return socialApplicationService.reportPost(command); }
    @Override public Long reportComment(ReportCommentCommand command) { return socialApplicationService.reportComment(command); }
}
