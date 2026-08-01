package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;
import java.time.LocalDateTime;

public interface OutboxRepository {

    SocialOutboxEvent save(SocialOutboxEvent event);
    void update(SocialOutboxEvent event);
    List<SocialOutboxEvent> findPending(LocalDateTime before, int limit);

}
