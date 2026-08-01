package com.novaplay.common.converter;

import java.util.List;

/**
 * Base MapStruct converter contract.
 *
 * <p>Module converters extend this interface and annotate themselves with
 * {@code @Mapper(config = NovaPlayMapstructConfig.class)}; the standard
 * conversion method set is inherited and generated automatically.
 */
public interface BaseConverter<S, T> {

    T toTarget(S source);

    S toSource(T target);

    List<T> toTargetList(List<S> sources);

    List<S> toSourceList(List<T> targets);
}
