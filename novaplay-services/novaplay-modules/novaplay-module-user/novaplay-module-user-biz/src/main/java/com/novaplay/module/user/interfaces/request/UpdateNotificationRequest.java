package com.novaplay.module.user.interfaces.request;

import lombok.Data;

import java.time.LocalTime;

/**
 * Update notification switches (站内信/短信/邮件/Push/营销/系统由
 * notify_order / notify_activity / notify_social 三个数据库开关承载)
 * and the do-not-disturb window; {@code null} keeps the current value.
 */
@Data
public class UpdateNotificationRequest {

    /** 订单/系统类通知开关. */
    private Boolean notifyOrder;

    /** 活动/营销类通知开关. */
    private Boolean notifyActivity;

    /** 社交类通知开关（关注/私信/点赞）. */
    private Boolean notifySocial;

    private LocalTime dndStartTime;

    private LocalTime dndEndTime;
}
