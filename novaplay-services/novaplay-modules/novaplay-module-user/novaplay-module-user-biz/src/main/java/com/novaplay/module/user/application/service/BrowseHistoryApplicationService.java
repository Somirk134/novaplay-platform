package com.novaplay.module.user.application.service;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.application.query.BrowseHistoryQuery;
import com.novaplay.module.user.domain.gateway.BrowseHistoryGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * Browse history use cases (浏览历史): record, recent list and clear.
 * Retention (capacity + TTL) is enforced by the gateway implementation.
 */
@Service
@RequiredArgsConstructor
public class BrowseHistoryApplicationService {

    private final BrowseHistoryGateway browseHistoryGateway;
    private final Clock clock;

    /**
     * 记录一次浏览.
     */
    public void record(Long userId, Long companionId) {
        browseHistoryGateway.record(userId, companionId, clock.millis());
    }

    /**
     * 最近浏览（陪玩师ID分页，新→旧）.
     */
    public PageResult<Long> recent(Long userId, BrowseHistoryQuery query) {
        long total = browseHistoryGateway.count(userId);
        List<Long> ids = browseHistoryGateway.recent(
                userId, query.getOffset(), query.getPageSize());
        return PageResult.of(ids, total, query.getPageNum(), query.getPageSize());
    }

    /**
     * 清空历史记录.
     */
    public void clear(Long userId) {
        browseHistoryGateway.clear(userId);
    }
}
