package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.novaplay.module.governance.domain.enums.ReviewStatus;
import com.novaplay.module.governance.domain.model.Review;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewRepositoryImplTest {

    @Mock private GovReviewMapper reviewMapper;
    @Mock private GovReviewDimensionMapper dimensionMapper;
    @Mock private GovReviewTagMapper tagMapper;
    @Mock private GovReviewMediaMapper mediaMapper;
    @InjectMocks private ReviewRepositoryImpl repository;

    private GovReviewDO fullRow() {
        GovReviewDO d = new GovReviewDO();
        d.setId(1L);
        d.setOrderId(100L);
        d.setUserId(10L);
        d.setCompanionId(20L);
        d.setOverallScore(BigDecimal.valueOf(5.0));
        d.setContent("好评");
        d.setStatus(ReviewStatus.PENDING.name());
        d.setIsAnonymous(false);
        d.setLikeCount(0);
        d.setImageCount(0);
        d.setIsDefault(false);
        d.setCreateTime(LocalDateTime.now());
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(reviewMapper.selectById(1L)).thenReturn(fullRow());
        when(dimensionMapper.selectList(any())).thenReturn(List.of());
        when(tagMapper.selectList(any())).thenReturn(List.of());
        when(mediaMapper.selectList(any())).thenReturn(List.of());
        Optional<Review> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Review review = Review.builder()
                .id(1L).orderId(100L).userId(10L).companionId(20L)
                .overallScore(BigDecimal.valueOf(5)).status(ReviewStatus.APPROVED)
                .likeCount(1).imageCount(0).anonymous(false)
                .dimensions(new java.util.ArrayList<>()).tags(new java.util.ArrayList<>())
                .media(new java.util.ArrayList<>()).build();
        repository.update(review);
        ArgumentCaptor<GovReviewDO> captor = ArgumentCaptor.forClass(GovReviewDO.class);
        verify(reviewMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ReviewStatus.APPROVED.name());
    }
}
