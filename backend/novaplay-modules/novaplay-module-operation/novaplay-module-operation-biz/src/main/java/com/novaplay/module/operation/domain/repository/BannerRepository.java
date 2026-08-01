package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Banner;
import java.util.List;
import java.util.Optional;

public interface BannerRepository {
    Optional<Banner> findById(Long id);
    List<Banner> findBySlot(String slotCode);
    List<Banner> findActiveBySlot(String slotCode);
    Banner save(Banner banner);
    void update(Banner banner);
    void deleteById(Long id);
}
