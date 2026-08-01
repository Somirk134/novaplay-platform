package com.novaplay.module.marketing.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.MarketingQueryApi;
import com.novaplay.module.marketing.api.dto.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Profile("standalone")
public class StandaloneMarketingQueryApiImpl implements MarketingQueryApi {
    @Override public List<UserCouponDTO> listUserCoupons(ListUserCouponsQuery query) { return Collections.emptyList(); }
    @Override public CouponTemplateDTO getCouponTemplate(GetCouponTemplateQuery query) { return new CouponTemplateDTO(); }
    @Override public CouponIssueDTO getCouponIssue(GetCouponIssueQuery query) { return new CouponIssueDTO(); }
    @Override public DiscountPreviewDTO previewCouponDiscount(PreviewCouponDiscountQuery query) { return new DiscountPreviewDTO(); }
    @Override public MembershipDTO getUserMembership(GetUserMembershipQuery query) { return new MembershipDTO(); }
    @Override public List<MembershipLevelDTO> listMembershipLevels() { return Collections.emptyList(); }
    @Override public List<GrowthLevelDTO> listGrowthLevels() { return Collections.emptyList(); }
    @Override public UserGrowthDTO getUserGrowth(GetUserGrowthQuery query) { return new UserGrowthDTO(); }
    @Override public List<TaskDTO> listTasks(ListTasksQuery query) { return Collections.emptyList(); }
    @Override public List<TaskRecordDTO> listUserTaskRecords(ListUserTaskRecordsQuery query) { return Collections.emptyList(); }
    @Override public CheckInStatusDTO getCheckInStatus(GetCheckInStatusQuery query) { return new CheckInStatusDTO(); }
    @Override public PageResult<InviteRecordDTO> listInviteRecords(ListInviteRecordsQuery query) { return PageResult.empty(1, 20); }
    @Override public PointAccountDTO getPointAccount(GetPointAccountQuery query) { return new PointAccountDTO(); }
    @Override public PageResult<PointRecordDTO> listPointRecords(ListPointRecordsQuery query) { return PageResult.empty(1, 20); }
}
