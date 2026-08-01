package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReviewApi;
import com.novaplay.module.governance.api.dto.*;
import com.novaplay.module.governance.application.command.*;
import com.novaplay.module.governance.application.service.ReviewApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewApiImpl implements ReviewApi {

    private final ReviewApplicationService applicationService;

    @Override
    public Long createReview(CreateReviewRequestDTO request) {
        CreateReviewCommand cmd = new CreateReviewCommand();
        cmd.setOrderId(request.getOrderId());
        cmd.setUserId(request.getUserId());
        cmd.setOverallScore(request.getOverallScore());
        cmd.setContent(request.getContent());
        cmd.setIsAnonymous(request.getIsAnonymous());
        if (request.getDimensions() != null) {
            cmd.setDimensions(request.getDimensions().stream().map(d -> {
                CreateReviewCommand.DimensionItem item = new CreateReviewCommand.DimensionItem();
                item.setDimensionCode(d.getDimensionCode());
                item.setScore(d.getScore());
                return item;
            }).collect(Collectors.toList()));
        }
        if (request.getTags() != null) {
            cmd.setTags(request.getTags().stream().map(ReviewTagDTO::getTagCode).collect(Collectors.toList()));
        }
        if (request.getMedia() != null) {
            cmd.setMedia(request.getMedia().stream().map(m -> {
                CreateReviewCommand.MediaItem item = new CreateReviewCommand.MediaItem();
                item.setMediaType(m.getMediaType());
                item.setOssFileId(m.getOssFileId());
                item.setMediaUrl(m.getMediaUrl());
                item.setThumbUrl(m.getThumbUrl());
                item.setDurationSec(m.getDurationSec());
                item.setSortOrder(m.getSortOrder());
                return item;
            }).collect(Collectors.toList()));
        }
        return applicationService.create(cmd);
    }

    @Override
    public Long appendReview(AppendReviewRequestDTO request) {
        AppendReviewCommand cmd = new AppendReviewCommand();
        cmd.setReviewId(request.getReviewId());
        cmd.setUserId(request.getUserId());
        cmd.setContent(request.getContent());
        return applicationService.append(cmd);
    }

    @Override
    public Long replyReview(ReplyReviewRequestDTO request) {
        ReplyReviewCommand cmd = new ReplyReviewCommand();
        cmd.setReviewId(request.getReviewId());
        cmd.setReplierId(request.getReplierId());
        cmd.setReplyType(request.getReplyType());
        cmd.setContent(request.getContent());
        return applicationService.reply(cmd);
    }

    @Override
    public void likeReview(Long reviewId, Long userId) {
        LikeReviewCommand cmd = new LikeReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setUserId(userId);
        applicationService.like(cmd);
    }

    @Override
    public void unlikeReview(Long reviewId, Long userId) {
        UnlikeReviewCommand cmd = new UnlikeReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setUserId(userId);
        applicationService.unlike(cmd);
    }

    @Override
    public void approveReview(Long reviewId, Long auditorId) {
        ApproveReviewCommand cmd = new ApproveReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setAuditorId(auditorId);
        applicationService.approve(cmd);
    }

    @Override
    public void rejectReview(Long reviewId, Long auditorId, String reason) {
        RejectReviewCommand cmd = new RejectReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setAuditorId(auditorId);
        cmd.setReason(reason);
        applicationService.reject(cmd);
    }

    @Override
    public void hideReview(Long reviewId, Long operatorId, String reason) {
        HideReviewCommand cmd = new HideReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setOperatorId(operatorId);
        cmd.setReason(reason);
        applicationService.hide(cmd);
    }

    @Override
    public void restoreReview(Long reviewId, Long operatorId) {
        RestoreReviewCommand cmd = new RestoreReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setOperatorId(operatorId);
        applicationService.restore(cmd);
    }

    @Override
    public void deleteReview(Long reviewId, Long operatorId, String reason) {
        DeleteReviewCommand cmd = new DeleteReviewCommand();
        cmd.setReviewId(reviewId);
        cmd.setOperatorId(operatorId);
        cmd.setReason(reason);
        applicationService.delete(cmd);
    }
}
