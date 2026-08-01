package com.novaplay.module.social.api;

import com.novaplay.module.social.api.dto.*;

public interface SocialApi {
    Long createPost(CreatePostCommand command);
    void updatePost(UpdatePostCommand command);
    void publishPost(PublishPostCommand command);
    void deletePost(DeletePostCommand command);
    void hidePost(HidePostCommand command);
    Long createComment(CreateCommentCommand command);
    void deleteComment(DeleteCommentCommand command);
    void like(LikeCommand command);
    void unlike(UnlikeCommand command);
    void favorite(FavoritePostCommand command);
    void cancelFavorite(UnfavoritePostCommand command);
    void follow(FollowCommand command);
    void unfollow(UnfollowCommand command);
    Long createTopic(CreateTopicCommand command);
    void updateTopic(UpdateTopicCommand command);
    void enableTopic(EnableTopicCommand command);
    void disableTopic(DisableTopicCommand command);
    void onlineTopic(OnlineTopicCommand command);
    void offlineTopic(OfflineTopicCommand command);
    void markTopicHot(MarkTopicHotCommand command);
    Long reportPost(ReportPostCommand command);
    Long reportComment(ReportCommentCommand command);
}
