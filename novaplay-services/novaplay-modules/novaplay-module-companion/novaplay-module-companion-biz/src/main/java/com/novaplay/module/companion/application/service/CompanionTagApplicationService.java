package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.command.UpdateTagsCommand;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.TagTargetType;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.TagRelation;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanionTagApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionTagRepository tagRepository;
    private final CompanionCacheGateway cacheGateway;

    @Transactional(rollbackFor = Exception.class)
    public void updateTags(UpdateTagsCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        String targetType = TagTargetType.COMPANION.name();
        for (TagRelation existing : tagRepository.findRelationsByTarget(targetType, cmd.getCompanionId())) {
            tagRepository.deleteRelation(existing.getId());
        }
        if (cmd.getTagIds() != null) {
            for (Long tagId : cmd.getTagIds()) {
                tagRepository.findById(tagId)
                        .orElseThrow(() -> new BusinessException(CompanionErrorCode.TAG_NOT_FOUND));
                tagRepository.saveRelation(TagRelation.bind(
                        TagTargetType.COMPANION, cmd.getCompanionId(), tagId, cmd.getCompanionId()));
            }
        }
        cacheGateway.evictProfile(cmd.getCompanionId());
    }
}
