package com.novaplay.module.operation.domain.model;

public final class AppVersionFactory {
    private AppVersionFactory() {}

    public static AppVersion create(String platform, String versionName, int versionCode,
                                    String releaseChannel, boolean forceUpdate,
                                    Integer minSupportVersionCode, String downloadUrl,
                                    int grayRatio, String releaseNotes) {
        return AppVersion.create(platform, versionName, versionCode, releaseChannel,
                forceUpdate, minSupportVersionCode, downloadUrl, grayRatio, releaseNotes);
    }
}
