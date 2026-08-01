package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.CreateTagCommand;
import com.novaplay.module.game.application.dto.TagDTO;
import com.novaplay.module.game.domain.enums.TagStatus;
import com.novaplay.module.game.domain.event.TagCreatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.GameTag;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameTagRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameTagApplicationService {

    private final GameTagRepository tagRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAssembler assembler;
    private final DomainEventPublisher eventPublisher;
    private final GameCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public TagDTO createTag(Long gameId, CreateTagCommand command) {
        catalogDomainService.requireGame(gameId);
        GameTag tag = tagRepository.save(GameTag.builder()
                .gameId(gameId)
                .tagCode(command.tagCode())
                .tagName(command.tagName())
                .status(TagStatus.ENABLED)
                .sortOrder(SortOrder.of(command.sortOrder()))
                .build());
        eventPublisher.publish(new TagCreatedEvent(gameId, tag.getId(), tag.getTagCode()));
        cacheGateway.evictGame(gameId);
        return assembler.toTagDTO(tag);
    }

    public List<TagDTO> listTags(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return tagRepository.findByGameId(gameId).stream().map(assembler::toTagDTO).toList();
    }
}
