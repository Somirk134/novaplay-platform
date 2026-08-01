package com.novaplay.module.user.application.query;

import com.novaplay.common.pojo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Paging query for the current user's browse history (最近浏览).
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BrowseHistoryQuery extends PageQuery {
}
