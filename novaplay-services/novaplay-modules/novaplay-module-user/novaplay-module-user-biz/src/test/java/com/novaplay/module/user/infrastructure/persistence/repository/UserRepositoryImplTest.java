package com.novaplay.module.user.infrastructure.persistence.repository;

import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DO ↔ domain mapping of the user_user repository: enum/VO
 * reconstruction, defensive defaults for legacy null columns and the
 * write-side field projection.
 */
@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserRepositoryImpl repository;

    private UserDO fullRow() {
        UserDO d = new UserDO();
        d.setId(1L);
        d.setAccountId(11L);
        d.setUserNo("U0001");
        d.setNickname("星河");
        d.setStatus("NORMAL");
        d.setIsRealNamed(true);
        d.setIsCompanion(false);
        d.setIsMember(true);
        d.setMemberLevel("GOLD");
        d.setUserLevel(3);
        d.setGrowthValue(650);
        d.setCreditScore(110);
        d.setInviteCode("INV001");
        d.setInviterUserId(9L);
        return d;
    }

    @Test
    @DisplayName("findById rebuilds enums and value objects from the row")
    void findById_mapsDomain() {
        when(userMapper.selectById(1L)).thenReturn(fullRow());

        Optional<User> found = repository.findById(1L);

        assertThat(found).isPresent();
        User user = found.get();
        assertThat(user.getStatus()).isEqualTo(UserStatus.NORMAL);
        assertThat(user.getNickname()).isEqualTo(Nickname.of("星河"));
        assertThat(user.getCreditScore()).isEqualTo(CreditScore.of(110));
        assertThat(user.isRealNamed()).isTrue();
        assertThat(user.getUserLevel()).isEqualTo(3);
        assertThat(user.getGrowthValue()).isEqualTo(650);
        assertThat(user.getInviterUserId()).isEqualTo(9L);
    }

    @Test
    @DisplayName("null level/growth/credit columns fall back to safe defaults")
    void findById_nullDefaults() {
        UserDO row = fullRow();
        row.setUserLevel(null);
        row.setGrowthValue(null);
        row.setCreditScore(null);
        when(userMapper.selectById(1L)).thenReturn(row);

        User user = repository.findById(1L).orElseThrow();

        assertThat(user.getUserLevel()).isEqualTo(1);
        assertThat(user.getGrowthValue()).isZero();
        assertThat(user.getCreditScore().value()).isEqualTo(CreditScore.INITIAL);
    }

    @Test
    @DisplayName("findById returns empty when the row is missing")
    void findById_missing() {
        when(userMapper.selectById(1L)).thenReturn(null);
        assertThat(repository.findById(1L)).isEmpty();
    }

    @Test
    @DisplayName("update projects the aggregate back onto the data object with its id")
    void update_projectsFields() {
        User user = User.builder()
                .id(1L).accountId(11L).userNo("U0001")
                .nickname(Nickname.of("星河")).status(UserStatus.NORMAL)
                .realNamed(true).companion(false).member(true).memberLevel("GOLD")
                .userLevel(3).growthValue(650).creditScore(CreditScore.of(110))
                .inviteCode("INV001").inviterUserId(9L)
                .build();

        repository.update(user);

        ArgumentCaptor<UserDO> captor = ArgumentCaptor.forClass(UserDO.class);
        verify(userMapper).updateById(captor.capture());
        UserDO saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(saved.getAccountId()).isEqualTo(11L);
        assertThat(saved.getNickname()).isEqualTo("星河");
        assertThat(saved.getStatus()).isEqualTo("NORMAL");
        assertThat(saved.getIsRealNamed()).isTrue();
        assertThat(saved.getUserLevel()).isEqualTo(3);
        assertThat(saved.getGrowthValue()).isEqualTo(650);
        assertThat(saved.getCreditScore()).isEqualTo(110);
    }
}
