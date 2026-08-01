package com.novaplay.module.social.api;

import com.novaplay.module.social.api.dto.*;

public interface SocialStatisticsApi {
    PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query);
    UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query);
    TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query);
    FollowStatisticsDTO getFollowStatistics(GetFollowStatisticsQuery query);
    SocialAdminStatisticsDTO getAdminStatistics();
}
