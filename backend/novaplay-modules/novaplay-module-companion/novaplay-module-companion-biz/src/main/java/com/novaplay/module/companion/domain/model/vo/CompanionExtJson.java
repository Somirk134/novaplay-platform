package com.novaplay.module.companion.domain.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanionExtJson {
    private String avatarUrl;
    private String coverUrl;
}
