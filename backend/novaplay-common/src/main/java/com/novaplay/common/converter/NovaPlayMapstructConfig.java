package com.novaplay.common.converter;

import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

/**
 * Shared MapStruct configuration: Spring component model, ignore
 * unmapped target properties (audit fields are filled by the framework).
 */
@MapperConfig(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NovaPlayMapstructConfig {
}
