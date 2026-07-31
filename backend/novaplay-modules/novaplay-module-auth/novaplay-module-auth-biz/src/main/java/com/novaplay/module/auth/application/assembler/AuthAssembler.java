package com.novaplay.module.auth.application.assembler;

import com.novaplay.module.auth.application.dto.LoginResultDTO;
import com.novaplay.module.auth.application.dto.MenuDTO;
import com.novaplay.module.auth.application.dto.OnlineSessionDTO;
import com.novaplay.module.auth.domain.model.LoginSession;
import com.novaplay.module.auth.domain.model.vo.IssuedToken;
import com.novaplay.module.auth.domain.model.vo.MenuNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hand-written assembler between domain objects and application DTOs
 * (MapStruct processor is not wired in this project).
 */
public final class AuthAssembler {

    private AuthAssembler() {
    }

    public static LoginResultDTO toLoginResult(Long accountId, IssuedToken token) {
        return LoginResultDTO.builder()
                .accountId(accountId)
                .tokenValue(token.tokenValue())
                .expiresInSeconds(token.timeoutSeconds())
                .build();
    }

    public static OnlineSessionDTO toOnlineSession(LoginSession session) {
        return OnlineSessionDTO.builder()
                .maskedToken(maskToken(session.getTokenValue()))
                .deviceId(session.getDeviceId())
                .clientType(session.getClientType() == null ? null : session.getClientType().name())
                .loginIp(session.getLoginIp())
                .expireAt(session.getExpireAt())
                .build();
    }

    /**
     * Build a sorted menu tree from the flat node list; orphan nodes
     * (missing parent) surface as roots to stay visible.
     */
    public static List<MenuDTO> toMenuTree(List<MenuNode> nodes) {
        Map<Long, MenuDTO> byId = new HashMap<>();
        for (MenuNode node : nodes) {
            byId.put(node.id(), toMenu(node));
        }
        List<MenuDTO> roots = new ArrayList<>();
        for (MenuDTO menu : byId.values()) {
            MenuDTO parent = menu.getParentId() == null ? null : byId.get(menu.getParentId());
            if (parent == null) {
                roots.add(menu);
            } else {
                parent.getChildren().add(menu);
            }
        }
        Comparator<MenuDTO> order = Comparator.comparing(MenuDTO::getSortOrder,
                Comparator.nullsLast(Comparator.naturalOrder()));
        byId.values().forEach(menu -> menu.getChildren().sort(order));
        roots.sort(order);
        return roots;
    }

    private static MenuDTO toMenu(MenuNode node) {
        return MenuDTO.builder()
                .id(node.id())
                .parentId(node.parentId())
                .name(node.name())
                .path(node.path())
                .component(node.component())
                .permission(node.permission())
                .sortOrder(node.sortOrder())
                .build();
    }

    private static String maskToken(String tokenValue) {
        if (tokenValue == null || tokenValue.length() <= 8) {
            return "****";
        }
        return tokenValue.substring(0, 4) + "****" + tokenValue.substring(tokenValue.length() - 4);
    }
}
