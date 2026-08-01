package com.novaplay.module.user.domain.model;

import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;

/**
 * User preference entity (user_preference, 003 §5.2): notification
 * switches, do-not-disturb window and the privacy settings JSON.
 *
 * <p>Channel-level switches (SMS / email / push) belong to
 * msg_user_preference in the message domain; see the Design Gap Report.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserPreference {

    private Long id;
    private Long userId;
    /** 订单通知（系统通知） */
    private boolean notifyOrder;
    /** 活动通知（营销通知） */
    private boolean notifyActivity;
    /** 社交通知（站内信） */
    private boolean notifySocial;
    private LocalTime dndStartTime;
    private LocalTime dndEndTime;
    private PrivacySettings privacy;

    /**
     * Default preference created together with the user aggregate.
     */
    public static UserPreference defaultsFor(Long userId) {
        return UserPreference.builder()
                .userId(userId)
                .notifyOrder(true)
                .notifyActivity(true)
                .notifySocial(true)
                .privacy(PrivacySettings.defaults())
                .build();
    }

    /**
     * Update notification switches; {@code null} keeps the current value.
     */
    public void updateNotification(Boolean order, Boolean activity, Boolean social,
                                   LocalTime dndStart, LocalTime dndEnd) {
        if (order != null) {
            this.notifyOrder = order;
        }
        if (activity != null) {
            this.notifyActivity = activity;
        }
        if (social != null) {
            this.notifySocial = social;
        }
        this.dndStartTime = dndStart;
        this.dndEndTime = dndEnd;
    }

    public void updatePrivacy(PrivacySettings privacy) {
        this.privacy = privacy;
    }
}
