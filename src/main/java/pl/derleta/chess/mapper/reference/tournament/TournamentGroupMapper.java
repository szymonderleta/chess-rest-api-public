package pl.derleta.chess.mapper.reference.tournament;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentGroupEntity;
import pl.derleta.chess.domain.model.reference.tournament.TournamentGroup;


/**
 * Mapper interface for converting between {@link TournamentGroupEntity} and {@link TournamentGroup}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface TournamentGroupMapper {

    /**
     * Maps a {@link TournamentGroupEntity} to a {@link TournamentGroup}.
     *
     * @param entity the {@link TournamentGroupEntity} to be mapped; must not be null
     * @return the mapped {@link TournamentGroup}
     */
    @Nonnull
    @Named("toModel")
    TournamentGroup toModel(@Nonnull TournamentGroupEntity entity);

}