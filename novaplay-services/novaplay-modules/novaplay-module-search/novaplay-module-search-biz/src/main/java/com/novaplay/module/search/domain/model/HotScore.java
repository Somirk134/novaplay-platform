package com.novaplay.module.search.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HotScore {
    private long score;
    private long searchCount;
    private long clickCount;
    private BigDecimal ctr;

    public void incrementSearch(long delta) {
        searchCount += delta;
        score += delta;
        recalculateCtr();
    }

    public void incrementClick(long delta) {
        clickCount += delta;
        recalculateCtr();
    }

    private void recalculateCtr() {
        if (searchCount <= 0) {
            ctr = BigDecimal.ZERO;
            return;
        }
        ctr = BigDecimal.valueOf(clickCount).divide(BigDecimal.valueOf(searchCount), 4, RoundingMode.HALF_UP);
    }
}
