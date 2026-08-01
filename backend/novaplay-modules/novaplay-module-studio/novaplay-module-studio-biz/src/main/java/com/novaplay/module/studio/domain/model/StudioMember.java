package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.MemberStatus;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.model.vo.MemberExtRemark;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StudioMember {

    private Long id;
    private Long studioId;
    private Long companionId;
    private Long userId;
    private MemberRole role;
    private Integer shareRatio;
    private MemberStatus status;
    private LocalDateTime joinedAt;
    private MemberExtRemark extRemark;

    public static StudioMember join(Long studioId, Long companionId, Long userId, MemberRole role, int shareRatio,
                                    LocalDateTime joinedAt) {
        return StudioMember.builder()
                .studioId(studioId)
                .companionId(companionId)
                .userId(userId)
                .role(role)
                .shareRatio(shareRatio)
                .status(MemberStatus.ACTIVE)
                .joinedAt(joinedAt)
                .extRemark(new MemberExtRemark())
                .build();
    }

    public static StudioMember invite(Long studioId, Long companionId, Long userId, MemberRole role) {
        return StudioMember.builder()
                .studioId(studioId)
                .companionId(companionId)
                .userId(userId)
                .role(role)
                .shareRatio(0)
                .status(MemberStatus.PENDING)
                .extRemark(new MemberExtRemark())
                .build();
    }

    public void approve(LocalDateTime joinedAt) {
        if (status != MemberStatus.PENDING) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_STATUS);
        }
        this.status = MemberStatus.ACTIVE;
        this.joinedAt = joinedAt;
    }

    public void quit() {
        if (status != MemberStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_STATUS);
        }
        this.status = MemberStatus.REMOVED;
    }

    public void remove() {
        if (status == MemberStatus.REMOVED) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_STATUS);
        }
        this.status = MemberStatus.REMOVED;
    }

    public void changeRole(MemberRole newRole) {
        if (status != MemberStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_STATUS);
        }
        if (role == MemberRole.OWNER) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_ROLE);
        }
        this.role = newRole;
    }

    public void promoteToOwner() {
        if (status != MemberStatus.ACTIVE) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_STATUS);
        }
        this.role = MemberRole.OWNER;
    }

    public void demoteFromOwner(MemberRole newRole) {
        if (role != MemberRole.OWNER) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_ROLE);
        }
        this.role = newRole;
    }

    public void updateSortOrder(int sortOrder) {
        ensureExtRemark();
        extRemark.setSortOrder(sortOrder);
    }

    public int sortOrder() {
        return extRemark == null || extRemark.getSortOrder() == null ? 0 : extRemark.getSortOrder();
    }

    public boolean isActive() {
        return status == MemberStatus.ACTIVE;
    }

    public boolean isOwner() {
        return role == MemberRole.OWNER;
    }

    private void ensureExtRemark() {
        if (extRemark == null) {
            extRemark = new MemberExtRemark();
        }
    }
}
