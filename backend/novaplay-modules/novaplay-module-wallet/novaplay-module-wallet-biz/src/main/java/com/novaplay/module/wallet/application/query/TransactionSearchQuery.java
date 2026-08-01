package com.novaplay.module.wallet.application.query;

import lombok.Data;

@Data
public class TransactionSearchQuery {
    private Long accountId;
    private int offset;
    private int limit;
}
