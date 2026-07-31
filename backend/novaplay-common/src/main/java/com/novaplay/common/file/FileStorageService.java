package com.novaplay.common.file;

import java.io.InputStream;
import java.time.Duration;

/**
 * Unified object storage service contract.
 */
public interface FileStorageService {

    String upload(String bucket, String objectKey, InputStream inputStream, long size, String contentType);

    String getPresignedUrl(String bucket, String objectKey, Duration expiry);

    void delete(String bucket, String objectKey);

    boolean exists(String bucket, String objectKey);
}
