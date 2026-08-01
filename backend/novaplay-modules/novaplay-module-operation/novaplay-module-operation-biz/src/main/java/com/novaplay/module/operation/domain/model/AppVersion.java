package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppVersion {
    private Long id;
    private String platform;
    private String versionName;
    private int versionCode;
    private String releaseChannel;
    private AppVersionStatus status;
    private boolean forceUpdate;
    private Integer minSupportVersionCode;
    private String downloadUrl;
    private int grayRatio;
    private String releaseNotes;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static AppVersion create(String platform, String versionName, int versionCode,
                                    String releaseChannel, boolean forceUpdate,
                                    Integer minSupportVersionCode, String downloadUrl,
                                    int grayRatio, String releaseNotes) {
        return AppVersion.builder()
                .platform(platform).versionName(versionName).versionCode(versionCode)
                .releaseChannel(releaseChannel == null ? "FULL" : releaseChannel)
                .status(AppVersionStatus.DRAFT).forceUpdate(forceUpdate)
                .minSupportVersionCode(minSupportVersionCode).downloadUrl(downloadUrl)
                .grayRatio(grayRatio).releaseNotes(releaseNotes).deleted(false)
                .build();
    }

    public void grayRelease(int grayRatio, LocalDateTime now) {
        if (status == AppVersionStatus.DEPRECATED) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = AppVersionStatus.GRAY;
        this.grayRatio = grayRatio;
        publishedAt = now;
    }

    public void fullRelease(LocalDateTime now) {
        status = AppVersionStatus.RELEASED;
        releaseChannel = "FULL";
        grayRatio = 100;
        publishedAt = now;
    }

    public boolean needsUpdate(int currentVersionCode) {
        return currentVersionCode < versionCode;
    }
}
