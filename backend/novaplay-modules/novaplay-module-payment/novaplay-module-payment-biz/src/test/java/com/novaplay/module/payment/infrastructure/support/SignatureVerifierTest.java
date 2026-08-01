package com.novaplay.module.payment.infrastructure.support;

import com.novaplay.module.payment.domain.channel.PaymentChannelStrategy;
import com.novaplay.module.payment.domain.enums.PayChannel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignatureVerifierTest {

    @Mock private PaymentChannelStrategy channelStrategy;
    @InjectMocks private SignatureVerifier verifier;

    @Test
    @DisplayName("verify delegates to channel strategy")
    void verifySuccess() {
        when(channelStrategy.verifyNotify(eq(PayChannel.WECHAT), any(), any())).thenReturn(true);
        assertThat(verifier.verify(PayChannel.WECHAT, "body", "sig")).isTrue();
    }

    @Test
    @DisplayName("verify returns false for empty signature")
    void verifyEmpty() {
        assertThat(verifier.verify(PayChannel.WECHAT, "body", "")).isFalse();
    }
}
