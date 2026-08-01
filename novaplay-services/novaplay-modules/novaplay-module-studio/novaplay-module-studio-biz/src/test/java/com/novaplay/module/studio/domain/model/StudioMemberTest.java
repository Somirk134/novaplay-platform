package com.novaplay.module.studio.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.MemberStatus;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudioMemberTest {

    @Test
    @DisplayName("join creates active member")
    void join() {
        StudioMember member = StudioMember.join(1L, 100L, 10L, MemberRole.MEMBER, 10,
                LocalDateTime.now());
        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(member.getRole()).isEqualTo(MemberRole.MEMBER);
    }

    @Test
    @DisplayName("invite creates pending member")
    void invite() {
        StudioMember member = StudioMember.invite(1L, 100L, 10L, MemberRole.MEMBER);
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    @DisplayName("quit removes active member")
    void quit() {
        StudioMember member = StudioMember.join(1L, 100L, 10L, MemberRole.MEMBER, 0, LocalDateTime.now());
        member.quit();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.REMOVED);
    }

    @Test
    @DisplayName("change role on owner throws")
    void changeRoleOwner() {
        StudioMember owner = StudioMember.join(1L, 100L, 10L, MemberRole.OWNER, 0, LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class, () -> owner.changeRole(MemberRole.ADMIN));
        assertThat(ex.getCode()).isEqualTo(StudioErrorCode.INVALID_MEMBER_ROLE.getCode());
    }

    @Test
    @DisplayName("sort order stored in ext remark")
    void sortOrder() {
        StudioMember member = StudioMember.join(1L, 100L, 10L, MemberRole.MEMBER, 0, LocalDateTime.now());
        member.updateSortOrder(5);
        assertThat(member.sortOrder()).isEqualTo(5);
    }
}
