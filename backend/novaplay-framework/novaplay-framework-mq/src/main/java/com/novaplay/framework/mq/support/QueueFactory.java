package com.novaplay.framework.mq.support;

import com.novaplay.common.constant.MqConstants;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;

/**
 * Factory for durable queues pre-wired to the platform dead letter
 * exchange. Business modules should declare their queues through this
 * factory so poison messages always end up in the DLX.
 */
public final class QueueFactory {

    private QueueFactory() {
    }

    /**
     * Durable queue whose rejected messages route to the platform DLX
     * with the given dead letter routing key (convention:
     * {@code novaplay.dlx.<queue-name>}).
     */
    public static Queue durableWithDlx(String name) {
        return QueueBuilder.durable(name)
                .deadLetterExchange(MqConstants.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey("novaplay.dlx." + name)
                .build();
    }
}
