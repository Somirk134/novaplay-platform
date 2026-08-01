package com.novaplay.module.operation.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_app_version")
public class AppVersionDO extends BaseEntity {
    private String platform;
    private String versionName;
    private Integer versionCode;
    private String releaseChannel;
    private String status;
    private Boolean forceUpdate;
    private Integer minSupportVersionCode;
    private String downloadUrl;
    private Integer grayRatio;
    private String releaseNotes;
    private java.time.LocalDateTime publishedAt;
    private String extJson;
}
