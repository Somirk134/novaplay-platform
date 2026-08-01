package com.novaplay.common.context;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * Authenticated user context propagated within a request.
 */
@Data
public class UserContext implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String nickname;
    private String userType;
    private Long tenantId;
    private String clientIp;
    private Set<String> roles = Collections.emptySet();
    private Set<String> permissions = Collections.emptySet();
}
