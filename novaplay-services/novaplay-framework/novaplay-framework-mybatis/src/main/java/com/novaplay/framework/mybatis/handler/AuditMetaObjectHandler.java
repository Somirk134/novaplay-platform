package com.novaplay.framework.mybatis.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.novaplay.common.constant.CommonConstants;
import com.novaplay.common.context.UserContextHolder;
import org.apache.ibatis.reflection.MetaObject;

import java.time.LocalDateTime;

/**
 * Fills {@code BaseEntity} audit columns automatically.
 *
 * <p>Insert: createTime/updateTime/createBy/updateBy/deleted/version.
 * Update: updateTime/updateBy. Operator comes from the thread-bound
 * {@link UserContextHolder}; null outside an authenticated request.
 */
public class AuditMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long userId = UserContextHolder.getUserId();
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        strictInsertFill(metaObject, "createBy", Long.class, userId);
        strictInsertFill(metaObject, "updateBy", Long.class, userId);
        strictInsertFill(metaObject, "deleted", Integer.class, CommonConstants.DELETED_NO);
        strictInsertFill(metaObject, "version", Long.class, CommonConstants.INITIAL_VERSION);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        strictUpdateFill(metaObject, "updateBy", Long.class, UserContextHolder.getUserId());
    }
}
