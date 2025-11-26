package pl.derleta.chess.mapper.season;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.season.SeasonTournamentPhaseResponse;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.reference.StatusMapper;
import pl.derleta.chess.mapper.reference.tournament.PhaseTypeMapper;


/**
 * Mapper interface for converting between {@link SeasonTournamentPhaseEntity}, {@link SeasonTournamentPhase},
 * and {@link SeasonTournamentPhaseResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link GameSaveMapper}, {@link GameSaveSeasonMapper}, {@link SeasonTournamentMapper},
 * {@link StatusMapper}, and {@link PhaseTypeMapper} are used to help with mapping related fields.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveMapper.class, GameSaveSeasonMapper.class, SeasonTournamentMapper.class,
                StatusMapper.class, PhaseTypeMapper.class})
public interface SeasonTournamentPhaseMapper {

    /**
     * Maps a {@link SeasonTournamentPhaseEntity} to a {@link SeasonTournamentPhase}.
     *
     * @param entity the {@link SeasonTournamentPhaseEntity} to be mapped; must not be null
     * @return the mapped {@link SeasonTournamentPhase}
     */
    @Nonnull
    @Named("toModel")
    SeasonTournamentPhase toModel(@Nonnull SeasonTournamentPhaseEntity entity);

    /**
     * Maps a {@link SeasonTournamentPhase} to a {@link SeasonTournamentPhaseResponse}.
     *
     * @param model the {@link SeasonTournamentPhase} to be mapped; must not be null
     * @return the mapped {@link SeasonTournamentPhaseResponse}
     */
    @Nonnull
    @Named("toResponse")
    SeasonTournamentPhaseResponse toResponse(@Nonnull SeasonTournamentPhase model);

    /**
     * Maps a {@link SeasonTournamentPhase} to a {@link SeasonTournamentPhaseEntity}.
     *
     * @param model the {@link SeasonTournamentPhase} to be mapped; must not be null
     * @return the mapped {@link SeasonTournamentPhaseEntity}
     */
    @Nonnull
    @Named("toEntity")
    SeasonTournamentPhaseEntity toEntity(@Nonnull SeasonTournamentPhase model);

}
