package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BannerDomainServiceTest {
    @Mock private BannerRepository repository;
    private BannerDomainService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { service = new BannerDomainService(repository); }

    @Test
    @DisplayName("require throws when not found")
    void requireNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> service.require(1L));
    }
}
