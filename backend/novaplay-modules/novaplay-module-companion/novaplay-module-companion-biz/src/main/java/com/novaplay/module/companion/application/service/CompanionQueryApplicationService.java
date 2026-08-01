package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionHomepageDTO;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.TagTargetType;
import com.novaplay.module.companion.domain.gateway.SocialStatisticsGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanionQueryApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionStatisticsRepository statisticsRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final CompanionGameRepository gameRepository;
    private final CompanionServiceRepository serviceRepository;
    private final CompanionTagRepository tagRepository;
    private final UserGateway userGateway;
    private final SocialStatisticsGateway socialStatisticsGateway;

    public CompanionDetailDTO getDetail(CompanionDetailQuery query) {
        Companion c = companionRepository.findById(query.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        CompanionDetailDTO.CompanionDetailDTOBuilder builder = CompanionDetailDTO.builder()
                .companionId(c.getId())
                .userId(c.getUserId())
                .companionNo(c.getCompanionNo().value())
                .status(c.getStatus().name())
                .intro(c.getIntro() == null ? null : c.getIntro().value())
                .avatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value())
                .coverUrl(c.coverUrl() == null ? null : c.coverUrl().value())
                .voiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value())
                .companionLevel(c.getCompanionLevel())
                .certifiedAt(c.getCertifiedAt())
                .tagNames(Collections.emptyList());
        statisticsRepository.findByCompanionId(c.getId()).ifPresent(s -> fillStats(builder, s));
        return builder.build();
    }

    public CompanionHomepageDTO getHomepage(Long companionId) {
        Companion c = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        String online = onlineStatusRepository.findByCompanionId(companionId)
                .map(s -> s.getStatus().name()).orElse("OFFLINE");
        AcceptStatus accept = acceptStatusRepository.findByCompanionId(companionId).orElse(null);
        Map<Long, String> tagMap = tagRepository.findAllEnabled().stream()
                .collect(Collectors.toMap(CompanionTag::getId, CompanionTag::getTagName));
        List<String> tagNames = tagRepository.findRelationsByTarget(TagTargetType.COMPANION.name(), companionId)
                .stream()
                .map(r -> tagMap.get(r.getTagId()))
                .filter(name -> name != null)
                .toList();
        CompanionHomepageDTO.CompanionHomepageDTOBuilder builder = CompanionHomepageDTO.builder()
                .companionId(c.getId())
                .companionNo(c.getCompanionNo().value())
                .nickname(userGateway.getNickname(c.getUserId()))
                .avatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value())
                .coverUrl(c.coverUrl() == null ? null : c.coverUrl().value())
                .intro(c.getIntro() == null ? null : c.getIntro().value())
                .voiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value())
                .companionLevel(c.getCompanionLevel())
                .onlineStatus(online)
                .acceptMode(accept == null ? "MANUAL" : accept.getAcceptMode().name())
                .acceptStatus(accept == null ? "OPEN" : accept.getAcceptStatus().name())
                .tagNames(tagNames)
                .games(buildGames(companionId))
                .services(buildServices(companionId));
        CompanionHomepageDTO.HomepageStatisticsDTO stats = statisticsRepository.findByCompanionId(companionId)
                .map(this::buildStats)
                .orElseGet(() -> CompanionHomepageDTO.HomepageStatisticsDTO.builder()
                        .favoriteCount(socialStatisticsGateway.getFavoriteCount(companionId))
                        .followCount(socialStatisticsGateway.getFollowCount(companionId))
                        .viewCount(socialStatisticsGateway.getViewCount(companionId))
                        .build());
        return builder.statistics(stats).build();
    }

    private List<CompanionHomepageDTO.HomepageGameDTO> buildGames(Long companionId) {
        return gameRepository.findByCompanionId(companionId).stream()
                .map(g -> CompanionHomepageDTO.HomepageGameDTO.builder()
                        .gameId(g.getGameId())
                        .gameName(g.getGameName())
                        .primary(g.isPrimary())
                        .areas(g.areas().stream().map(GameArea::getAreaName).toList())
                        .ranks(g.ranks().stream().map(GameRank::getRankName).toList())
                        .heroes(g.heroes().stream().map(GameHero::getHeroName).toList())
                        .positions(g.positions().stream().map(GamePosition::getPositionName).toList())
                        .skillStatus(g.getSkill() == null ? null : g.getSkill().getStatus().name())
                        .build())
                .toList();
    }

    private List<CompanionHomepageDTO.HomepageServiceDTO> buildServices(Long companionId) {
        return serviceRepository.findByCompanionId(companionId).stream()
                .map(s -> CompanionHomepageDTO.HomepageServiceDTO.builder()
                        .serviceId(s.getId())
                        .title(s.getServiceTitle())
                        .status(s.getStatus().name())
                        .prices(s.prices().stream()
                                .map(p -> CompanionHomepageDTO.HomepagePriceDTO.builder()
                                        .pricingType(p.getPricingType().name())
                                        .label(p.getPricingLabel())
                                        .unitPrice(p.getUnitPrice())
                                        .defaultPrice(p.isDefaultPrice())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    private CompanionHomepageDTO.HomepageStatisticsDTO buildStats(CompanionStatistics s) {
        return CompanionHomepageDTO.HomepageStatisticsDTO.builder()
                .avgRating(s.getAvgRating() == null ? null : s.getAvgRating().doubleValue())
                .reviewCount(s.getReviewCount())
                .orderCount(s.getOrderCount())
                .completionRate(s.getCompletionRate() == null ? null : s.getCompletionRate().doubleValue())
                .favoriteCount(socialStatisticsGateway.getFavoriteCount(s.getCompanionId()))
                .followCount(socialStatisticsGateway.getFollowCount(s.getCompanionId()))
                .viewCount(socialStatisticsGateway.getViewCount(s.getCompanionId()))
                .build();
    }

    private void fillStats(CompanionDetailDTO.CompanionDetailDTOBuilder builder, CompanionStatistics s) {
        builder.avgRating(s.getAvgRating() == null ? null : s.getAvgRating().doubleValue());
        builder.orderCount(s.getOrderCount());
    }
}
