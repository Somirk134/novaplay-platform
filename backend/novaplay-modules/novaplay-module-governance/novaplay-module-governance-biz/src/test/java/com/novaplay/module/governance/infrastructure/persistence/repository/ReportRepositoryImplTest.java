package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Evidence;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportEvidenceDO;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovOutboxEventMapper;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportEvidenceMapper;
import com.novaplay.module.governance.infrastructure.persistence.mapper.GovReportMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportRepositoryImplTest {

    @Mock private GovReportMapper reportMapper;
    @Mock private GovReportEvidenceMapper evidenceMapper;
    @Mock private GovOutboxEventMapper outboxMapper;
    @InjectMocks private ReportRepositoryImpl repository;

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        GovReportDO row = new GovReportDO();
        row.setId(1L);
        row.setReporterId(10L);
        row.setTargetType(ReportTargetType.POST.name());
        row.setTargetId(100L);
        row.setReportType(ReportType.FRAUD.name());
        row.setStatus(ReportStatus.PENDING.name());
        row.setCreateTime(LocalDateTime.now());
        when(reportMapper.selectById(1L)).thenReturn(row);
        when(evidenceMapper.selectList(any())).thenReturn(List.of());
        Optional<Report> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getTargetType()).isEqualTo(ReportTargetType.POST);
    }

    @Test
    @DisplayName("save inserts report and evidence")
    void save() {
        Report report = Report.builder()
                .reporterId(10L).targetType(ReportTargetType.COMMENT).targetId(5L)
                .reportType(ReportType.HARASSMENT).status(ReportStatus.PENDING)
                .evidences(List.of(Evidence.builder().ossFileId(1L).sortOrder(0).build()))
                .build();
        when(reportMapper.insert(any(GovReportDO.class))).thenAnswer(inv -> {
            GovReportDO d = inv.getArgument(0);
            d.setId(99L);
            return 1;
        });
        when(reportMapper.selectById(99L)).thenAnswer(inv -> {
            GovReportDO d = new GovReportDO();
            d.setId(99L);
            d.setReporterId(10L);
            d.setTargetType(ReportTargetType.COMMENT.name());
            d.setTargetId(5L);
            d.setReportType(ReportType.HARASSMENT.name());
            d.setStatus(ReportStatus.PENDING.name());
            return d;
        });
        when(evidenceMapper.selectList(any())).thenReturn(List.of(new GovReportEvidenceDO()));
        Report saved = repository.save(report, List.of());
        assertThat(saved.getId()).isEqualTo(99L);
        verify(evidenceMapper).insert(any(GovReportEvidenceDO.class));
    }
}
