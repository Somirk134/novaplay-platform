package com.novaplay.module.user.application.query;

import com.novaplay.common.pojo.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Paging query for following / follower lists; {@code userId} defaults
 * to the current login user when absent.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FollowListQuery extends PageQuery {

    private Long userId;
}
