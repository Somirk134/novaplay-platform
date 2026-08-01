package com.novaplay.module.user.application.query;

import com.novaplay.common.pojo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Paging query for the current user's blacklist (黑名单列表).
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BlacklistQuery extends PageQuery {
}
