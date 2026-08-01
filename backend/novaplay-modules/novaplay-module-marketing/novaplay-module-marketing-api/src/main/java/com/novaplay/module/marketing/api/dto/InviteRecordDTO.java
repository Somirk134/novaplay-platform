package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class InviteRecordDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private Long inviterId;
    private Long inviteeId;
    private String inviteCode;
    private String status;
    private LocalDateTime invitedAt;
    private LocalDateTime acceptedAt;
}
