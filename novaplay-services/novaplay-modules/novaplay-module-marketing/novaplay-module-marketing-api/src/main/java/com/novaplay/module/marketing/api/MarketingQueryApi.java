package com.novaplay.module.marketing.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.dto.*;

import java.util.List;

public interface MarketingQueryApi {
    List<UserCouponDTO> listUserCoupons(ListUserCouponsQuery query);
    CouponTemplateDTO getCouponTemplate(GetCouponTemplateQuery query);
    CouponIssueDTO getCouponIssue(GetCouponIssueQuery query);
    DiscountPreviewDTO previewCouponDiscount(PreviewCouponDiscountQuery query);
    MembershipDTO getUserMembership(GetUserMembershipQuery query);
    List<MembershipLevelDTO> listMembershipLevels();
    List<GrowthLevelDTO> listGrowthLevels();
    UserGrowthDTO getUserGrowth(GetUserGrowthQuery query);
    List<TaskDTO> listTasks(ListTasksQuery query);
    List<TaskRecordDTO> listUserTaskRecords(ListUserTaskRecordsQuery query);
    CheckInStatusDTO getCheckInStatus(GetCheckInStatusQuery query);
    PageResult<InviteRecordDTO> listInviteRecords(ListInviteRecordsQuery query);
    PointAccountDTO getPointAccount(GetPointAccountQuery query);
    PageResult<PointRecordDTO> listPointRecords(ListPointRecordsQuery query);
}
