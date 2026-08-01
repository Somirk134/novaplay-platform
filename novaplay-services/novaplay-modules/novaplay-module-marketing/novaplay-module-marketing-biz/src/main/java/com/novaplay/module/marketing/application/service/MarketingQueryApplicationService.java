package com.novaplay.module.marketing.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.application.assembler.MarketingAssembler;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingQueryApplicationService {
    private final UserCouponRepository userCouponRepository;
    private final CouponTemplateRepository couponTemplateRepository;
    private final CouponIssueRepository couponIssueRepository;
    private final MembershipRepository membershipRepository;
    private final GrowthLevelRepository growthLevelRepository;
    private final UserGrowthRepository userGrowthRepository;
    private final TaskRepository taskRepository;
    private final TaskRecordRepository taskRecordRepository;
    private final CheckInRecordRepository checkInRecordRepository;
    private final InviteRecordRepository inviteRecordRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointRecordRepository pointRecordRepository;
    private final CouponApplicationService couponApplicationService;

    public PageResult<UserCouponDTO> listUserCoupons(ListUserCouponsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<UserCoupon> coupons = userCouponRepository.findByUserId(query.getUserId(), query.getStatus(), offset, size);
        List<UserCouponDTO> list = coupons.stream().map(MarketingAssembler::toUserCouponDTO).toList();
        long total = userCouponRepository.countByUserId(query.getUserId(), query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public UserCouponDTO getUserCoupon(Long id, Long userId) {
        UserCoupon coupon = userCouponRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
        if (!coupon.getUserId().equals(userId)) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        return MarketingAssembler.toUserCouponDTO(coupon);
    }

    public List<UserCouponDTO> listUserCouponsForApi(ListUserCouponsQuery query) {
        return listUserCoupons(query).getList();
    }

    public CouponTemplateDTO getCouponTemplate(GetCouponTemplateQuery query) {
        CouponTemplate template = couponTemplateRepository.findById(query.getTemplateId())
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
        return MarketingAssembler.toCouponTemplateDTO(template);
    }

    public CouponIssueDTO getCouponIssue(GetCouponIssueQuery query) {
        CouponIssue issue = couponIssueRepository.findById(query.getIssueId())
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
        return MarketingAssembler.toCouponIssueDTO(issue);
    }

    public DiscountPreviewDTO previewCouponDiscount(PreviewCouponDiscountQuery query) {
        return couponApplicationService.previewDiscount(query);
    }

    public MembershipDTO getUserMembership(GetUserMembershipQuery query) {
        return membershipRepository.findActiveByUserId(query.getUserId())
                .map(MarketingAssembler::toMembershipDTO).orElse(null);
    }

    public List<MembershipLevelDTO> listMembershipLevels() {
        return growthLevelRepository.findByOwnerType(GrowthOwnerType.USER).stream()
                .map(MarketingAssembler::toMembershipLevelDTO).toList();
    }

    public List<GrowthLevelDTO> listGrowthLevels() {
        return growthLevelRepository.findByOwnerType(GrowthOwnerType.USER).stream()
                .map(MarketingAssembler::toGrowthLevelDTO).toList();
    }

    public UserGrowthDTO getUserGrowth(GetUserGrowthQuery query) {
        return userGrowthRepository.findByUserId(query.getUserId(), GrowthOwnerType.USER)
                .map(MarketingAssembler::toUserGrowthDTO).orElse(new UserGrowthDTO());
    }

    public PageResult<TaskDTO> listTasks(ListTasksQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<Task> tasks = taskRepository.findByTypeAndStatus(query.getTaskType(), query.getStatus(), offset, size);
        List<TaskDTO> list = tasks.stream().map(MarketingAssembler::toTaskDTO).toList();
        long total = taskRepository.countByTypeAndStatus(query.getTaskType(), query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public List<TaskDTO> listTasksForApi(ListTasksQuery query) {
        return listTasks(query).getList();
    }

    public PageResult<TaskRecordDTO> listUserTaskRecords(ListUserTaskRecordsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<TaskRecord> records = taskRecordRepository.findByUserId(query.getUserId(), query.getStatus(), offset, size);
        List<TaskRecordDTO> list = records.stream().map(MarketingAssembler::toTaskRecordDTO).toList();
        long total = taskRecordRepository.countByUserId(query.getUserId(), query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public List<TaskRecordDTO> listUserTaskRecordsForApi(ListUserTaskRecordsQuery query) {
        return listUserTaskRecords(query).getList();
    }

    public CheckInStatusDTO getCheckInStatus(GetCheckInStatusQuery query) {
        return checkInRecordRepository.findLatestByUserId(query.getUserId())
                .map(record -> {
                    boolean today = record.getCheckinDate().equals(java.time.LocalDate.now());
                    return MarketingAssembler.toCheckInStatusDTO(today, record.getContinuousDays(), record.getCheckinDate());
                })
                .orElseGet(() -> {
                    CheckInStatusDTO dto = new CheckInStatusDTO();
                    dto.setCheckedInToday(false);
                    dto.setContinuousDays(0);
                    return dto;
                });
    }

    public PageResult<InviteRecordDTO> listInviteRecords(ListInviteRecordsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<InviteRecord> records = inviteRecordRepository.findByInviterId(query.getInviterId(), query.getStatus(), offset, size);
        List<InviteRecordDTO> list = records.stream().map(MarketingAssembler::toInviteRecordDTO).toList();
        long total = inviteRecordRepository.countByInviterId(query.getInviterId(), query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public PointAccountDTO getPointAccount(GetPointAccountQuery query) {
        return pointAccountRepository.findByUserId(query.getUserId())
                .map(MarketingAssembler::toPointAccountDTO).orElse(null);
    }

    public PageResult<PointRecordDTO> listPointRecords(ListPointRecordsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<PointRecord> records = pointRecordRepository.findByUserId(query.getUserId(), offset, size);
        List<PointRecordDTO> list = records.stream().map(MarketingAssembler::toPointRecordDTO).toList();
        long total = pointRecordRepository.countByUserId(query.getUserId());
        return PageResult.of(list, total, page, size);
    }

    public PageResult<CouponTemplateDTO> listCouponTemplates(ListCouponTemplatesQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<CouponTemplate> templates = couponTemplateRepository.findByStatus(query.getStatus(), offset, size);
        List<CouponTemplateDTO> list = templates.stream().map(MarketingAssembler::toCouponTemplateDTO).toList();
        long total = couponTemplateRepository.countByStatus(query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public PageResult<CouponIssueDTO> listCouponIssues(ListCouponIssuesQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<CouponIssue> issues = couponIssueRepository.findByTemplateId(query.getTemplateId(), query.getStatus(), offset, size);
        List<CouponIssueDTO> list = issues.stream().map(MarketingAssembler::toCouponIssueDTO).toList();
        long total = couponIssueRepository.countByTemplateId(query.getTemplateId(), query.getStatus());
        return PageResult.of(list, total, page, size);
    }

    public PageResult<MembershipDTO> listMemberships(ListMembershipsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<Membership> memberships = membershipRepository.findByUserId(query.getUserId(), offset, size);
        List<MembershipDTO> list = memberships.stream().map(MarketingAssembler::toMembershipDTO).toList();
        long total = membershipRepository.countByUserId(query.getUserId());
        return PageResult.of(list, total, page, size);
    }

    public PageResult<CheckInRecordDTO> listCheckInRecords(ListCheckInRecordsQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? 20 : Math.min(query.getSize(), 50);
        int offset = (page - 1) * size;
        List<CheckInRecord> records = checkInRecordRepository.findByUserId(
                query.getUserId(), query.getCheckinDateFrom(), query.getCheckinDateTo(), offset, size);
        List<CheckInRecordDTO> list = records.stream().map(MarketingAssembler::toCheckInRecordDTO).toList();
        long total = checkInRecordRepository.countByUserId(
                query.getUserId(), query.getCheckinDateFrom(), query.getCheckinDateTo());
        return PageResult.of(list, total, page, size);
    }
}
