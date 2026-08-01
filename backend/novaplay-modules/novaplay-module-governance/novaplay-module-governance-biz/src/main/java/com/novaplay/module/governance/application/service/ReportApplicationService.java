package com.novaplay.module.governance.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;
import com.novaplay.module.governance.application.assembler.ReportAssembler;
import com.novaplay.module.governance.application.command.AcceptReportCommand;
import com.novaplay.module.governance.application.command.CancelReportCommand;
import com.novaplay.module.governance.application.command.CloseReportCommand;
import com.novaplay.module.governance.application.command.CreateReportCommand;
import com.novaplay.module.governance.application.query.QueryReportQuery;
import com.novaplay.module.governance.application.query.QueryReportStatisticsQuery;
import com.novaplay.module.governance.application.support.ReportOutboxFactory;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.factory.ReportFactory;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import com.novaplay.module.governance.domain.service.ReportDomainService;
import com.novaplay.module.governance.domain.specification.ReportSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class ReportApplicationService {

    private final ReportRepository reportRepository;
    private final ReportDomainService reportDomainService;
    private final ReportCacheGateway cacheGateway;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public CreateReportResponse createReport(CreateReportCommand cmd) {
        LocalDateTime now = LocalDateTime.now(clock);
        reportDomainService.archiveClosedIfPresent(cmd.getReporterId(), cmd.getTargetType(), cmd.getTargetId());
        ReportSpecification.assertNoActiveReport(
                reportRepository.findActiveByReporterAndTarget(cmd.getReporterId(), cmd.getTargetType(), cmd.getTargetId()));
        Report report = ReportFactory.create(cmd.getReporterId(), cmd.getTargetType(), cmd.getTargetId(),
                cmd.getReportType(), cmd.getReason(), cmd.getEvidence(), now);
        report = reportRepository.save(report, List.of());
        List<GovOutboxEvent> outboxEvents = ReportOutboxFactory.forCreated(report, now);
        reportRepository.saveOutboxEvents(outboxEvents);
        evictCaches(report);
        return ReportAssembler.toCreateResponse(report);
    }

    public Optional<ReportDetailDTO> queryReport(QueryReportQuery query) {
        Optional<ReportDetailDTO> cached = cacheGateway.getDetail(query.getReportId());
        if (cached.isPresent()) {
            return cached;
        }
        return reportRepository.findById(query.getReportId()).map(report -> {
            ReportDetailDTO dto = ReportAssembler.toDetail(report);
            cacheGateway.putDetail(dto);
            return dto;
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelReport(CancelReportCommand cmd) {
        Report report = reportRepository.findById(cmd.getReportId())
                .orElseThrow(() -> new BusinessException(ReportErrorCode.GOV_REPORT_NOT_FOUND));
        if (report.getStatus().isTerminal() && report.getResult() == ReportResult.CANCELLED) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        report.cancel(cmd.getReporterId(), now);
        reportRepository.update(report, List.of(ReportOutboxFactory.forClosed(report, now)));
        evictCaches(report);
    }

    @Transactional(rollbackFor = Exception.class)
    public void acceptReport(AcceptReportCommand cmd) {
        Report report = reportRepository.findById(cmd.getReportId())
                .orElseThrow(() -> new BusinessException(ReportErrorCode.GOV_REPORT_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        report.moveToInReview(now);
        reportRepository.update(report, List.of(ReportOutboxFactory.forUpdated(report, cmd.getOperatorId(), now)));
        evictCaches(report);
    }

    @Transactional(rollbackFor = Exception.class)
    public void closeReport(CloseReportCommand cmd) {
        Report report = reportRepository.findById(cmd.getReportId())
                .orElseThrow(() -> new BusinessException(ReportErrorCode.GOV_REPORT_NOT_FOUND));
        ReportResult result;
        try {
            result = ReportResult.from(cmd.getResult());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        if (result == null || result == ReportResult.CANCELLED) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        LocalDateTime now = LocalDateTime.now(clock);
        report.close(result, cmd.getOperatorId(), now);
        reportRepository.update(report, List.of(ReportOutboxFactory.forClosed(report, now)));
        evictCaches(report);
    }

    public ReportStatisticsDTO queryReportStatistics(QueryReportStatisticsQuery query) {
        ReportRepository.ReportTargetStatistics stats =
                reportRepository.countByTarget(query.getTargetType(), query.getTargetId());
        return ReportAssembler.toStatistics(query.getTargetType(), query.getTargetId(), stats);
    }

    private void evictCaches(Report report) {
        cacheGateway.evictDetail(report.getId());
        cacheGateway.evictPending(report.getTargetType().name(), report.getTargetId());
        if (report.getTargetType() == ReportTargetType.REVIEW) {
            cacheGateway.evictReviewPending(report.getTargetId());
        }
    }
}
