package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.ImportResultDTO;
import com.novaplay.module.operation.api.dto.ImportSensitiveWordsCommand;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.SensitiveWordDictionaryChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.SensitiveWord;
import com.novaplay.module.operation.domain.model.SensitiveWordFactory;
import com.novaplay.module.operation.domain.repository.SensitiveWordRepository;
import com.novaplay.module.operation.domain.service.SensitiveWordDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SensitiveWordApplicationService {
    private final SensitiveWordRepository sensitiveWordRepository;
    private final SensitiveWordDomainService sensitiveWordDomainService;
    private final OperationCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public ImportResultDTO importWords(ImportSensitiveWordsCommand command) {
        ImportResultDTO result = new ImportResultDTO();
        result.setSuccessCount(0);
        result.setFailCount(0);
        result.setFailReasons(new ArrayList<>());
        if (command.getWords() == null) return result;
        List<SensitiveWord> batch = new ArrayList<>();
        for (String word : command.getWords()) {
            try {
                SensitiveWord sw = SensitiveWordFactory.create(word, command.getCategory(), command.getLevel());
                if (sensitiveWordRepository.findByNormalized(sw.getWordNormalized(), sw.getCategory()).isPresent()) {
                    throw new BusinessException(OperationErrorCode.DUPLICATE_SENSITIVE_WORD);
                }
                batch.add(sw);
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception ex) {
                result.setFailCount(result.getFailCount() + 1);
                result.getFailReasons().add(word + ": " + ex.getMessage());
            }
        }
        sensitiveWordRepository.saveBatch(batch);
        eventPublisher.publish(new SensitiveWordDictionaryChangedEvent(batch.size()));
        cacheGateway.evictSensitiveDict();
        return result;
    }
}
