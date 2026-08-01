package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Companion favorite list item (收藏列表).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long companionId;
    private LocalDateTime favoritedAt;
}
