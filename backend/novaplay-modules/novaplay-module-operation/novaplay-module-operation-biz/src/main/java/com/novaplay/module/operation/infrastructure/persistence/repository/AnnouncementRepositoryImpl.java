package com.novaplay.module.operation.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.model.Announcement;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;
import com.novaplay.module.operation.infrastructure.converter.OperationPersistenceConverter;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AnnouncementDO;
import com.novaplay.module.operation.infrastructure.persistence.dataobject.AnnouncementReadDO;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AnnouncementMapper;
import com.novaplay.module.operation.infrastructure.persistence.mapper.AnnouncementReadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class AnnouncementRepositoryImpl implements AnnouncementRepository {
    private final AnnouncementMapper mapper;
    private final AnnouncementReadMapper readMapper;

    @Override public Optional<Announcement> findById(Long id) {
        return Optional.ofNullable(OperationPersistenceConverter.toAnnouncement(mapper.selectById(id)));
    }

    @Override public List<Announcement> findPublished(String category, int offset, int limit) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getDeleted, 0)
                .orderByDesc(AnnouncementDO::getPinned, AnnouncementDO::getPinOrder, AnnouncementDO::getPublishedAt);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        q.last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(OperationPersistenceConverter::toAnnouncement).toList();
    }

    @Override public long countPublished(String category) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getDeleted, 0);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        return mapper.selectCount(q);
    }

    @Override public long countPinned(String category) {
        var q = Wrappers.lambdaQuery(AnnouncementDO.class)
                .eq(AnnouncementDO::getStatus, AnnouncementStatus.PUBLISHED.name())
                .eq(AnnouncementDO::getPinned, true).eq(AnnouncementDO::getDeleted, 0);
        if (category != null && !category.isBlank()) q.eq(AnnouncementDO::getCategory, category);
        return mapper.selectCount(q);
    }

    @Override public Announcement save(Announcement announcement) {
        AnnouncementDO row = OperationPersistenceConverter.toAnnouncementDO(announcement);
        mapper.insert(row);
        return Announcement.builder().id(row.getId()).title(announcement.getTitle())
                .content(announcement.getContent()).category(announcement.getCategory())
                .status(announcement.getStatus()).pinned(announcement.isPinned())
                .pinOrder(announcement.getPinOrder()).publishedAt(announcement.getPublishedAt())
                .withdrawnAt(announcement.getWithdrawnAt()).readCount(announcement.getReadCount())
                .coverUrl(announcement.getCoverUrl()).extJson(announcement.getExtJson())
                .deleted(announcement.isDeleted()).build();
    }

    @Override public void update(Announcement announcement) {
        mapper.updateById(OperationPersistenceConverter.toAnnouncementDO(announcement));
    }

    @Override public boolean existsRead(Long announcementId, Long userId) {
        return readMapper.selectCount(Wrappers.lambdaQuery(AnnouncementReadDO.class)
                .eq(AnnouncementReadDO::getAnnouncementId, announcementId)
                .eq(AnnouncementReadDO::getUserId, userId)) > 0;
    }

    @Override public void saveRead(Long announcementId, Long userId) {
        AnnouncementReadDO row = new AnnouncementReadDO();
        row.setAnnouncementId(announcementId);
        row.setUserId(userId);
        row.setReadAt(LocalDateTime.now());
        readMapper.insert(row);
    }
}
