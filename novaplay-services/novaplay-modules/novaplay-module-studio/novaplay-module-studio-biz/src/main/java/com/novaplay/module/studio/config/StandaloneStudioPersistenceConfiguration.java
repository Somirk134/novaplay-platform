package com.novaplay.module.studio.config;

import com.novaplay.module.studio.domain.model.StudioApply;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneStudioPersistenceConfiguration {

    @Bean
    public StudioRepository studioRepository() {
        return new StudioRepository() {
            @Override public Optional<Studio> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Studio> findByOwnerId(Long ownerId) { return Optional.empty(); }
            @Override public Optional<Studio> findByStudioNo(String studioNo) { return Optional.empty(); }
            @Override public boolean existsByOwnerId(Long ownerId) { return false; }
            @Override public List<Studio> findActive(int limit) { return List.of(); }
            @Override public List<Studio> findRecommended(int limit) { return List.of(); }
            @Override public Studio save(Studio studio) { return studio; }
            @Override public void update(Studio studio) { }
        };
    }

    @Bean
    public StudioApplyRepository studioApplyRepository() {
        return new StudioApplyRepository() {
            @Override public Optional<StudioApply> findById(Long id) { return Optional.empty(); }
            @Override public Optional<StudioApply> findPendingByUserId(Long userId) { return Optional.empty(); }
            @Override public StudioApply save(StudioApply apply) { return apply; }
            @Override public void update(StudioApply apply) { }
        };
    }

    @Bean
    public StudioMemberRepository studioMemberRepository() {
        return new StudioMemberRepository() {
            @Override public Optional<StudioMember> findById(Long id) { return Optional.empty(); }
            @Override public Optional<StudioMember> findByStudioIdAndCompanionId(Long s, Long c) { return Optional.empty(); }
            @Override public List<StudioMember> findByStudioId(Long studioId) { return List.of(); }
            @Override public List<StudioMember> findActiveByStudioId(Long studioId) { return List.of(); }
            @Override public Optional<StudioMember> findActiveByCompanionId(Long companionId) { return Optional.empty(); }
            @Override public Optional<StudioMember> findOwnerByStudioId(Long studioId) { return Optional.empty(); }
            @Override public StudioMember save(StudioMember member) { return member; }
            @Override public void update(StudioMember member) { }
        };
    }
}
