package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.SensitiveWord;
import java.util.List;
import java.util.Optional;

public interface SensitiveWordRepository {
    Optional<SensitiveWord> findById(Long id);
    Optional<SensitiveWord> findByNormalized(String wordNormalized, String category);
    List<SensitiveWord> findEnabled();
    SensitiveWord save(SensitiveWord word);
    void update(SensitiveWord word);
    void deleteById(Long id);
    void saveBatch(List<SensitiveWord> words);
}
