package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import com.novaplay.module.governance.infrastructure.converter.ReportPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovOutboxEventDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportEvidenceDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovOutboxEventMapper;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportEvidenceMapper;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReportRepositoryImpl implements ReportRepository {

    private final GovReportMapper reportMapper;
    private final GovReportEvidenceMapper evidenceMapper;
    private final GovOutboxEventMapper outboxMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Report save(Report report, List<GovOutboxEvent> outboxEvents) {
        GovReportDO row = ReportPersistenceConverter.toDO(report);
        reportMapper.insert(row);
        Long reportId = row.getId();
        report.assignId(reportId);
        if (report.getEvidences() != null) {
            for (var e : report.getEvidences()) {
                evidenceMapper.insert(ReportPersistenceConverter.toEvidenceDO(e, reportId));
            }
        }
        insertOutbox(outboxEvents);
        return findById(reportId).orElseThrow();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOutboxEvents(List<GovOutboxEvent> outboxEvents) {
        insertOutbox(outboxEvents);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Report update(Report report, List<GovOutboxEvent> outboxEvents) {
        reportMapper.updateById(ReportPersistenceConverter.toDO(report));
        insertOutbox(outboxEvents);
        return findById(report.getId()).orElseThrow();
    }

    @Override
    public Optional<Report> findById(Long reportId) {
        GovReportDO row = reportMapper.selectById(reportId);
        if (row == null) {
            return Optional.empty();
        }
        List<GovReportEvidenceDO> evidences = evidenceMapper.selectList(
                Wrappers.lambdaQuery(GovReportEvidenceDO.class).eq(GovReportEvidenceDO::getReportId, reportId));
        return Optional.of(ReportPersistenceConverter.toDomain(row, evidences));
    }

    @Override
    public Optional<Report> findByReporterAndTarget(Long reporterId, String targetType, Long targetId) {
        GovReportDO row = reportMapper.selectOne(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getReporterId, reporterId)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return loadWithEvidence(row);
    }

    @Override
    public Optional<Report> findActiveByReporterAndTarget(Long reporterId, String targetType, Long targetId) {
        GovReportDO row = reportMapper.selectOne(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getReporterId, reporterId)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .in(GovReportDO::getStatus, ReportStatus.PENDING.name(), ReportStatus.IN_REVIEW.name())
                .last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return loadWithEvidence(row);
    }

    @Override
    public void softDelete(Long reportId) {
        reportMapper.deleteById(reportId);
    }

    @Override
    public ReportTargetStatistics countByTarget(String targetType, Long targetId) {
        long pending = reportMapper.selectCount(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .eq(GovReportDO::getStatus, ReportStatus.PENDING.name()));
        long inReview = reportMapper.selectCount(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .eq(GovReportDO::getStatus, ReportStatus.IN_REVIEW.name()));
        long closed = reportMapper.selectCount(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .eq(GovReportDO::getStatus, ReportStatus.CLOSED.name()));
        long accepted = reportMapper.selectCount(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .eq(GovReportDO::getStatus, ReportStatus.CLOSED.name())
                .eq(GovReportDO::getResult, ReportResult.ACCEPTED.name()));
        GovReportDO latest = reportMapper.selectOne(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, targetType)
                .eq(GovReportDO::getTargetId, targetId)
                .orderByDesc(GovReportDO::getCreateTime)
                .last("LIMIT 1"));
        LocalDateTime lastReportedAt = latest == null ? null : latest.getCreateTime();
        return new ReportTargetStatistics(pending, inReview, closed, accepted, lastReportedAt);
    }

    private Optional<Report> loadWithEvidence(GovReportDO row) {
        List<GovReportEvidenceDO> evidences = evidenceMapper.selectList(
                Wrappers.lambdaQuery(GovReportEvidenceDO.class).eq(GovReportEvidenceDO::getReportId, row.getId()));
        return Optional.of(ReportPersistenceConverter.toDomain(row, evidences));
    }

    private void insertOutbox(List<GovOutboxEvent> outboxEvents) {
        if (outboxEvents == null) {
            return;
        }
        for (GovOutboxEvent event : outboxEvents) {
            outboxMapper.insert(ReportPersistenceConverter.toOutboxDO(event));
        }
    }
}
