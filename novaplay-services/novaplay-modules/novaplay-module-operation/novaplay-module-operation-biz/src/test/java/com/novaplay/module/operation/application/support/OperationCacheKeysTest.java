package com.novaplay.module.operation.application.support;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OperationCacheKeysTest {
    @Test void keys() {
        assertEquals("ops:banner:HOME", OperationCacheKeys.banner("HOME"));
        assertEquals("ops:announcement:ALL", OperationCacheKeys.announcement("ALL"));
        assertEquals("ops:campaign:C1", OperationCacheKeys.campaign("C1"));
        assertEquals("ops:campaign:list:ONLINE", OperationCacheKeys.campaignList("ONLINE"));
        assertEquals("ops:recommend:HOT", OperationCacheKeys.recommend("HOT"));
        assertEquals("ops:home:APP", OperationCacheKeys.home("APP"));
        assertEquals("ops:startup:ANDROID", OperationCacheKeys.startup("ANDROID"));
        assertEquals("ops:version:IOS", OperationCacheKeys.version("IOS"));
        assertEquals("ops:sensitive:dict", OperationCacheKeys.sensitiveDict());
        assertEquals("ops:mq:idempotent:e1", OperationCacheKeys.mqIdempotent("e1"));
        assertNotNull(OperationCacheKeys.BANNER_TTL);
        assertNotNull(OperationCacheKeys.MQ_IDEMPOTENT_TTL);
    }
}
