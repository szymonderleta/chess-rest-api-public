package pl.derleta.chess.mapper.reference.tournament;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.tournament.PhaseTypeEntity;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;

/**
 * Mapper interface for converting between {@link PhaseTypeEntity} and {@link PhaseType}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface PhaseTypeMapper {

    /**
     * Maps a {@link PhaseTypeEntity} to a {@link PhaseType}.
     *
     * @param entity the {@link PhaseTypeEntity} to be mapped; must not be null
     * @return the mapped {@link PhaseType}
     */
    @Nonnull
    @Named("toModel")
    PhaseType toModel(@Nonnull PhaseTypeEntity entity);

}
