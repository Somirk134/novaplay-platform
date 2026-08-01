package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Announcement;
import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository {
    Optional<Announcement> findById(Long id);
    List<Announcement> findPublished(String category, int offset, int limit);
    long countPublished(String category);
    long countPinned(String category);
    Announcement save(Announcement announcement);
    void update(Announcement announcement);
    boolean existsRead(Long announcementId, Long userId);
    void saveRead(Long announcementId, Long userId);
}
