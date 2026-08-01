package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.model.ReviewReport;
import com.novaplay.module.governance.domain.repository.ReviewReportRepository;
import com.novaplay.module.governance.infrastructure.converter.ReviewPersistenceConverter;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportEvidenceDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportEvidenceMapper;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class ReviewReportRepositoryImpl implements ReviewReportRepository {

    private final GovReportMapper reportMapper;
    private final GovReportEvidenceMapper evidenceMapper;

    @Override
    public ReviewReport save(ReviewReport report) {
        GovReportDO d = ReviewPersistenceConverter.toReportDO(report);
        reportMapper.insert(d);
        Long reportId = d.getId();
        if (report.getEvidences() != null) {
            for (var e : report.getEvidences()) {
                evidenceMapper.insert(ReviewPersistenceConverter.toEvidenceDO(e, reportId));
            }
        }
        return findById(reportId).orElseThrow();
    }

    @Override
    public Optional<ReviewReport> findById(Long reportId) {
        GovReportDO row = reportMapper.selectById(reportId);
        if (row == null) return Optional.empty();
        List<GovReportEvidenceDO> evidences = evidenceMapper.selectList(
                Wrappers.lambdaQuery(GovReportEvidenceDO.class).eq(GovReportEvidenceDO::getReportId, reportId));
        return Optional.of(ReviewPersistenceConverter.toReportDomain(row, evidences));
    }

    @Override
    public Optional<ReviewReport> findByReviewAndReporter(Long reviewId, Long reporterId) {
        GovReportDO row = reportMapper.selectOne(Wrappers.lambdaQuery(GovReportDO.class)
                .eq(GovReportDO::getTargetType, ReportTargetType.REVIEW.name())
                .eq(GovReportDO::getTargetId, reviewId)
                .eq(GovReportDO::getReporterId, reporterId).last("LIMIT 1"));
        if (row == null) return Optional.empty();
        List<GovReportEvidenceDO> evidences = evidenceMapper.selectList(
                Wrappers.lambdaQuery(GovReportEvidenceDO.class).eq(GovReportEvidenceDO::getReportId, row.getId()));
        return Optional.of(ReviewPersistenceConverter.toReportDomain(row, evidences));
    }
}
