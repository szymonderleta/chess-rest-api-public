package pl.derleta.chess.mapper.temp;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.temp.TempTournamentPhaseEntity;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.reference.tournament.PhaseTypeMapper;
import pl.derleta.chess.mapper.reference.tournament.TournamentMapper;


/**
 * Mapper interface for converting between {@link TempTournamentPhaseEntity} and {@link TempTournamentPhase}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link TournamentMapper} and {@link PhaseTypeMapper} are used to assist with mapping related fields.
 */
@Mapper(componentModel = "spring", uses = {TournamentMapper.class, PhaseTypeMapper.class})
public interface TempTournamentPhaseMapper {

    /**
     * Maps a {@link TempTournamentPhaseEntity} to a {@link TempTournamentPhase}.
     *
     * @param entity the {@link TempTournamentPhaseEntity} to be mapped; must not be null
     * @return the mapped {@link TempTournamentPhase}
     */
    @Nonnull
    @Named("toModel")
    TempTournamentPhase toModel(@Nonnull TempTournamentPhaseEntity entity);

}
