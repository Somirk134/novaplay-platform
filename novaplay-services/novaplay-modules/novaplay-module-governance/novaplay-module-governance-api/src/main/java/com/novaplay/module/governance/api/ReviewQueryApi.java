package com.novaplay.module.governance.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.governance.api.dto.ReviewDetailDTO;
import com.novaplay.module.governance.api.dto.ReviewListItemDTO;
import com.novaplay.module.governance.api.dto.ReviewableDTO;
import java.util.Optional;

public interface ReviewQueryApi {
    Optional<ReviewDetailDTO> getReviewById(Long reviewId, Long viewerId);
    PageResult<ReviewListItemDTO> listByCompanion(Long companionId, int page, int size, String sort);
    PageResult<ReviewListItemDTO> listByStudio(Long studioId, int page, int size, String sort);
    PageResult<ReviewListItemDTO> listByUser(Long userId, int page, int size);
    Optional<ReviewDetailDTO> getByOrderId(Long orderId);
    ReviewableDTO checkReviewable(Long orderId, Long userId);
}
