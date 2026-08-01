package com.novaplay.module.marketing.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class MembershipDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long id;
    private Long userId;
    private String levelCode;
    private String status;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Boolean autoRenew;
}
