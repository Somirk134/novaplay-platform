package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.service.MarketingQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingQueryApiImpl implements MarketingQueryApi {
    private final MarketingQueryApplicationService queryService;

    @Override public List<UserCouponDTO> listUserCoupons(ListUserCouponsQuery query) { return queryService.listUserCouponsForApi(query); }
    @Override public CouponTemplateDTO getCouponTemplate(GetCouponTemplateQuery query) { return queryService.getCouponTemplate(query); }
    @Override public CouponIssueDTO getCouponIssue(GetCouponIssueQuery query) { return queryService.getCouponIssue(query); }
    @Override public DiscountPreviewDTO previewCouponDiscount(PreviewCouponDiscountQuery query) { return queryService.previewCouponDiscount(query); }
    @Override public MembershipDTO getUserMembership(GetUserMembershipQuery query) { return queryService.getUserMembership(query); }
    @Override public List<MembershipLevelDTO> listMembershipLevels() { return queryService.listMembershipLevels(); }
    @Override public List<GrowthLevelDTO> listGrowthLevels() { return queryService.listGrowthLevels(); }
    @Override public UserGrowthDTO getUserGrowth(GetUserGrowthQuery query) { return queryService.getUserGrowth(query); }
    @Override public List<TaskDTO> listTasks(ListTasksQuery query) { return queryService.listTasksForApi(query); }
    @Override public List<TaskRecordDTO> listUserTaskRecords(ListUserTaskRecordsQuery query) { return queryService.listUserTaskRecordsForApi(query); }
    @Override public CheckInStatusDTO getCheckInStatus(GetCheckInStatusQuery query) { return queryService.getCheckInStatus(query); }
    @Override public PageResult<InviteRecordDTO> listInviteRecords(ListInviteRecordsQuery query) { return queryService.listInviteRecords(query); }
    @Override public PointAccountDTO getPointAccount(GetPointAccountQuery query) { return queryService.getPointAccount(query); }
    @Override public PageResult<PointRecordDTO> listPointRecords(ListPointRecordsQuery query) { return queryService.listPointRecords(query); }
}
