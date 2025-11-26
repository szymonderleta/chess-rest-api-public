package pl.derleta.chess.mapper.reference.tournament;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentTypeEntity;
import pl.derleta.chess.domain.model.reference.tournament.TournamentType;


/**
 * Mapper interface for converting between {@link TournamentTypeEntity} and {@link TournamentType}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface TournamentTypeMapper {

    /**
     * Maps a {@link TournamentTypeEntity} to a {@link TournamentType}.
     *
     * @param entity the {@link TournamentTypeEntity} to be mapped; must not be null
     * @return the mapped {@link TournamentType}
     */
    @Nonnull
    @Named("toModel")
    TournamentType toModel(@Nonnull TournamentTypeEntity entity);

}
