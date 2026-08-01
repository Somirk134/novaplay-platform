package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.governance.api.ReviewQueryApi;
import com.novaplay.module.governance.api.dto.ReviewableDTO;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import com.novaplay.module.governance.api.dto.ReviewListItemDTO;
import com.novaplay.module.governance.application.query.*;
import com.novaplay.module.governance.application.service.ReviewQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewQueryApiImpl implements ReviewQueryApi {

    private final ReviewQueryApplicationService queryService;

    @Override
    public Optional<ReviewDetailDTO> getReviewById(Long reviewId, Long viewerId) {
        QueryReviewQuery query = new QueryReviewQuery();
        query.setReviewId(reviewId);
        query.setViewerId(viewerId);
        return Optional.of(queryService.getById(query));
    }

    @Override
    public PageResult<ReviewListItemDTO> listByCompanion(Long companionId, int page, int size, String sort) {
        CompanionReviewListQuery query = new CompanionReviewListQuery();
        query.setCompanionId(companionId);
        query.setPage(page);
        query.setSize(size);
        query.setSort(sort);
        return queryService.listByCompanion(query);
    }

    @Override
    public PageResult<ReviewListItemDTO> listByStudio(Long studioId, int page, int size, String sort) {
        StudioReviewListQuery query = new StudioReviewListQuery();
        query.setStudioId(studioId);
        query.setPage(page);
        query.setSize(size);
        query.setSort(sort);
        return queryService.listByStudio(query);
    }

    @Override
    public PageResult<ReviewListItemDTO> listByUser(Long userId, int page, int size) {
        ReviewListQuery query = new ReviewListQuery();
        query.setUserId(userId);
        query.setPage(page);
        query.setSize(size);
        return queryService.listByUser(query);
    }

    @Override
    public Optional<ReviewDetailDTO> getByOrderId(Long orderId) {
        OrderReviewQuery query = new OrderReviewQuery();
        query.setOrderId(orderId);
        return queryService.getByOrder(query);
    }

    @Override
    public ReviewableDTO checkReviewable(Long orderId, Long userId) {
        CheckReviewableQuery query = new CheckReviewableQuery();
        query.setOrderId(orderId);
        query.setUserId(userId);
        return queryService.checkReviewable(query);
    }
}
