package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User aggregate repository backed by user_user.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Optional<User> findByAccountId(Long accountId) {
        UserDO found = userMapper.selectOne(Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getAccountId, accountId)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUserNo(String userNo) {
        UserDO found = userMapper.selectOne(Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUserNo, userNo)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public User save(User user) {
        UserDO userDO = toDataObject(user);
        userMapper.insert(userDO);
        return toDomain(userMapper.selectById(userDO.getId()));
    }

    @Override
    public void update(User user) {
        UserDO userDO = toDataObject(user);
        userDO.setId(user.getId());
        userMapper.updateById(userDO);
    }

    private User toDomain(UserDO d) {
        return User.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .userNo(d.getUserNo())
                .nickname(Nickname.of(d.getNickname()))
                .status(UserStatus.valueOf(d.getStatus()))
                .realNamed(Boolean.TRUE.equals(d.getIsRealNamed()))
                .companion(Boolean.TRUE.equals(d.getIsCompanion()))
                .member(Boolean.TRUE.equals(d.getIsMember()))
                .memberLevel(d.getMemberLevel())
                .userLevel(d.getUserLevel() == null ? 1 : d.getUserLevel())
                .growthValue(d.getGrowthValue() == null ? 0 : d.getGrowthValue())
                .creditScore(CreditScore.of(d.getCreditScore() == null
                        ? CreditScore.INITIAL : d.getCreditScore()))
                .inviteCode(d.getInviteCode())
                .inviterUserId(d.getInviterUserId())
                .createdAt(d.getCreateTime())
                .build();
    }

    private UserDO toDataObject(User user) {
        UserDO d = new UserDO();
        d.setAccountId(user.getAccountId());
        d.setUserNo(user.getUserNo());
        d.setNickname(user.getNickname().value());
        d.setStatus(user.getStatus().name());
        d.setIsRealNamed(user.isRealNamed());
        d.setIsCompanion(user.isCompanion());
        d.setIsMember(user.isMember());
        d.setMemberLevel(user.getMemberLevel());
        d.setUserLevel(user.getUserLevel());
        d.setGrowthValue(user.getGrowthValue());
        d.setCreditScore(user.getCreditScore().value());
        d.setInviteCode(user.getInviteCode());
        d.setInviterUserId(user.getInviterUserId());
        return d;
    }
}
