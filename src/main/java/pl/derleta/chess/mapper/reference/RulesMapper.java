package pl.derleta.chess.mapper.reference;

import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.model.reference.Rules;

/**
 * Mapper interface for converting between {@link RulesEntity} and {@link Rules}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface RulesMapper {

    /**
     * Maps a {@link RulesEntity} to a {@link Rules}.
     *
     * @param entity the {@link RulesEntity} to be mapped; must not be null
     * @return the mapped {@link Rules}
     */
    @NonNull
    @Named("toModel")
    Rules toModel(@NonNull RulesEntity entity);

    /**
     * Maps a {@link Rules} to a {@link RulesEntity}.
     *
     * @param model the {@link Rules} to be mapped; must not be null
     * @return the mapped {@link RulesEntity}
     */
    @NonNull
    @Named("toEntity")
    RulesEntity toEntity(@NonNull Rules model);

}
