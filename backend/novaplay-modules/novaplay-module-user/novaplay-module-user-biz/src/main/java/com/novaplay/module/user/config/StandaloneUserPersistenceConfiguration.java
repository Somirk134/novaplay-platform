package com.novaplay.module.user.config;

import com.novaplay.module.user.domain.model.DeactivateApply;
import com.novaplay.module.user.domain.model.Favorite;
import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.common.pojo.PageQuery;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.user.domain.repository.DeactivateApplyRepository;
import com.novaplay.module.user.domain.repository.FavoriteRepository;
import com.novaplay.module.user.domain.repository.RealNameApplyRepository;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Optional;

/**
 * No-op persistence beans for the standalone profile (no DataSource).
 */
@Configuration
@Profile("standalone")
public class StandaloneUserPersistenceConfiguration {

    @Bean
    public UserRepository userRepository() {
        return new UserRepository() {
            @Override
            public Optional<User> findById(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<User> findByAccountId(Long accountId) {
                return Optional.empty();
            }

            @Override
            public Optional<User> findByUserNo(String userNo) {
                return Optional.empty();
            }

            @Override
            public User save(User user) {
                return user;
            }

            @Override
            public void update(User user) {
            }
        };
    }

    @Bean
    public UserProfileRepository userProfileRepository() {
        return new UserProfileRepository() {
            @Override
            public Optional<UserProfile> findByUserId(Long userId) {
                return Optional.empty();
            }

            @Override
            public UserProfile save(UserProfile profile) {
                return profile;
            }

            @Override
            public void update(UserProfile profile) {
            }
        };
    }

    @Bean
    public UserPreferenceRepository userPreferenceRepository() {
        return new UserPreferenceRepository() {
            @Override
            public Optional<UserPreference> findByUserId(Long userId) {
                return Optional.empty();
            }

            @Override
            public UserPreference save(UserPreference preference) {
                return preference;
            }

            @Override
            public void update(UserPreference preference) {
            }
        };
    }

    @Bean
    public UserSecuritySettingRepository userSecuritySettingRepository() {
        return new UserSecuritySettingRepository() {
            @Override
            public Optional<UserSecuritySetting> findByUserId(Long userId) {
                return Optional.empty();
            }

            @Override
            public UserSecuritySetting save(UserSecuritySetting setting) {
                return setting;
            }

            @Override
            public void update(UserSecuritySetting setting) {
            }
        };
    }

    @Bean
    public RealNameApplyRepository realNameApplyRepository() {
        return new RealNameApplyRepository() {
            @Override
            public Optional<RealNameApply> findById(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<RealNameApply> findLatestByUserId(Long userId) {
                return Optional.empty();
            }

            @Override
            public boolean existsApprovedByIdCard(IdCardNo idCard) {
                return false;
            }

            @Override
            public RealNameApply save(RealNameApply apply) {
                return apply;
            }

            @Override
            public void update(RealNameApply apply) {
            }
        };
    }

    @Bean
    public FavoriteRepository favoriteRepository() {
        return new FavoriteRepository() {
            @Override
            public boolean exists(Long userId, Long companionId) {
                return false;
            }

            @Override
            public long countByUserId(Long userId) {
                return 0;
            }

            @Override
            public PageResult<Favorite> pageByUserId(Long userId, PageQuery query) {
                return PageResult.empty(query.getPageNum(), query.getPageSize());
            }

            @Override
            public Favorite save(Favorite favorite) {
                return favorite;
            }

            @Override
            public void remove(Long userId, Long companionId) {
            }
        };
    }

    @Bean
    public DeactivateApplyRepository deactivateApplyRepository() {
        return new DeactivateApplyRepository() {
            @Override
            public Optional<DeactivateApply> findById(Long id) {
                return Optional.empty();
            }

            @Override
            public Optional<DeactivateApply> findOngoingByUserId(Long userId) {
                return Optional.empty();
            }

            @Override
            public DeactivateApply save(DeactivateApply apply) {
                return apply;
            }

            @Override
            public void update(DeactivateApply apply) {
            }
        };
    }
}
