package com.novaplay.module.user.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.user.application.service.UserRegistrationApplicationService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Consumes the identity domain's AccountRegistered event and provisions
 * the user aggregate (002 §6.8 注册成功 → 用户域).
 *
 * <p>The queue/binding beans live in {@code UserModuleConfiguration};
 * processing is idempotent through the account_id lookup in the
 * application service.
 */
@Slf4j
@Component
public class AccountRegisteredConsumer
        extends AbstractEventConsumer<AccountRegisteredConsumer.AccountRegisteredPayload> {

    public static final String QUEUE = "user.account.registered.queue";

    private final UserRegistrationApplicationService registrationApplicationService;

    public AccountRegisteredConsumer(UserRegistrationApplicationService registrationApplicationService) {
        super(AccountRegisteredPayload.class);
        this.registrationApplicationService = registrationApplicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<AccountRegisteredPayload> envelope) {
        AccountRegisteredPayload payload = envelope.getPayload();
        if (payload == null || payload.getAccountId() == null) {
            log.warn("AccountRegistered event without accountId, ignored: eventId={}",
                    envelope.getEventId());
            return;
        }
        registrationApplicationService.registerFromAccount(payload.getAccountId(), null, null);
    }

    /**
     * Loose projection of the identity AccountRegisteredEvent payload;
     * unknown fields are ignored by the JSON codec.
     */
    @Data
    public static class AccountRegisteredPayload {
        private Long accountId;
        private String registerSource;
        private String registerIp;
    }
}
