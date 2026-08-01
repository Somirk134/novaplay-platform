package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.SensitiveWordStatus;
import com.novaplay.module.operation.domain.model.SensitiveWord;
import com.novaplay.module.operation.domain.repository.SensitiveWordRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.SensitiveWordDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.SensitiveWordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class SensitiveWordRepositoryImpl implements SensitiveWordRepository {
    private final SensitiveWordMapper mapper;

    @Override public Optional<SensitiveWord> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toSensitiveWord(mapper.selectById(id)));
    }

    @Override public Optional<SensitiveWord> findByNormalized(String wordNormalized, String category) {
        SensitiveWordDO row = mapper.selectOne(Wrappers.lambdaQuery(SensitiveWordDO.class)
                .eq(SensitiveWordDO::getWordNormalized, wordNormalized)
                .eq(SensitiveWordDO::getCategory, category)
                .eq(SensitiveWordDO::getDeleted, 0));
        return Optional.ofNullable(OperationPersistenceConverter.toSensitiveWord(row));
    }

    @Override public List<SensitiveWord> findEnabled() {
        return mapper.selectList(Wrappers.lambdaQuery(SensitiveWordDO.class)
                .eq(SensitiveWordDO::getStatus, SensitiveWordStatus.ENABLED.name())
                .eq(SensitiveWordDO::getDeleted, 0))
                .stream().map(OperationPersistenceConverter::toSensitiveWord).toList();
    }

    @Override public SensitiveWord save(SensitiveWord word) {
        SensitiveWordDO row = toDO(word);
        mapper.insert(row);
        return SensitiveWord.builder().id(row.getId()).word(word.getWord())
                .wordNormalized(word.getWordNormalized()).category(word.getCategory())
                .level(word.getLevel()).status(word.getStatus()).source(word.getSource())
                .extJson(word.getExtJson()).deleted(word.isDeleted()).build();
    }

    @Override public void update(SensitiveWord word) { mapper.updateById(toDO(word)); }
    @Override public void deleteById(Long id) { mapper.deleteById(id); }

    @Override public void saveBatch(List<SensitiveWord> words) {
        for (SensitiveWord word : words) save(word);
    }

    private SensitiveWordDO toDO(SensitiveWord word) {
        SensitiveWordDO d = new SensitiveWordDO();
        d.setId(word.getId());
        d.setWord(word.getWord());
        d.setWordNormalized(word.getWordNormalized());
        d.setCategory(word.getCategory());
        d.setLevel(word.getLevel());
        d.setStatus(word.getStatus().name());
        d.setSource(word.getSource());
        d.setExtJson(word.getExtJson());
        d.setDeleted(word.isDeleted() ? 1 : 0);
        return d;
    }
}
