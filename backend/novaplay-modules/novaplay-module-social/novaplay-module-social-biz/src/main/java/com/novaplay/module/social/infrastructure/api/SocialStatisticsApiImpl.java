package com.novaplay.module.social.infrastructure.api;

import com.novaplay.module.social.api.SocialStatisticsApi;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialStatisticsApiImpl implements SocialStatisticsApi {
    private final SocialStatisticsApplicationService statisticsService;

    @Override public PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query) { return statisticsService.getPostStatistics(query); }
    @Override public UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query) { return statisticsService.getUserSocialStatistics(query); }
    @Override public TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query) { return statisticsService.getTopicStatistics(query); }
    @Override public FollowStatisticsDTO getFollowStatistics(GetFollowStatisticsQuery query) { return statisticsService.getFollowStatistics(query); }
    @Override public SocialAdminStatisticsDTO getAdminStatistics() { return statisticsService.getAdminStatistics(); }
}
