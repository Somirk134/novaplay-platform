package com.novaplay.module.payment.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChannelPayResultDTO {

    private String paymentNo;
    private String payChannel;
    private String payInfo;
    private String channelTradeNo;
    private boolean success;
    private String errorMessage;
}
