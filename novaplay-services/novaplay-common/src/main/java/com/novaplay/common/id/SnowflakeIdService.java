package com.novaplay.common.id;

import cn.hutool.core.lang.Snowflake;

/**
 * Snowflake-based {@link IdService} implementation.
 */
public class SnowflakeIdService implements IdService {

    private final Snowflake snowflake;

    public SnowflakeIdService(long workerId, long datacenterId) {
        this.snowflake = new Snowflake(workerId, datacenterId);
    }

    @Override
    public long nextId() {
        return snowflake.nextId();
    }

    @Override
    public String nextIdStr() {
        return snowflake.nextIdStr();
    }
}
