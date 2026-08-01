package com.novaplay.module.user.application.query;

import com.novaplay.common.pojo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Paging query for the current user's companion favorites (收藏列表).
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FavoriteListQuery extends PageQuery {
}
