package com.novaplay.module.governance.domain.service;

import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;

import java.util.Optional;

public class ReportDomainService {

    private final ReportRepository reportRepository;

    public ReportDomainService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public void archiveClosedIfPresent(Long reporterId, String targetType, Long targetId) {
        Optional<Report> existing = reportRepository.findByReporterAndTarget(reporterId, targetType, targetId);
        if (existing.isPresent() && !existing.get().isActive()) {
            reportRepository.softDelete(existing.get().getId());
        }
    }
}
