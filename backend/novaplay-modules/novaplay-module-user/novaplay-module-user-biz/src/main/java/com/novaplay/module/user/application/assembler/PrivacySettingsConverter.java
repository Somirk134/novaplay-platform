package com.novaplay.module.user.application.assembler;

import com.novaplay.common.converter.BaseConverter;
import com.novaplay.common.converter.NovaPlayMapstructConfig;
import com.novaplay.module.user.application.dto.PrivacySettingsDTO;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import org.mapstruct.Mapper;

/**
 * MapStruct converter between the privacy settings value object and its
 * DTO mirror.
 */
@Mapper(config = NovaPlayMapstructConfig.class)
public interface PrivacySettingsConverter extends BaseConverter<PrivacySettings, PrivacySettingsDTO> {
}
