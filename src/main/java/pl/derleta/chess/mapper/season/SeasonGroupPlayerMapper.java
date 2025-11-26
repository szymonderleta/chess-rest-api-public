package pl.derleta.chess.mapper.season;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.response.season.SeasonGroupPlayerResponse;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;


/**
 * Mapper interface for converting between {@link SeasonGroupPlayerEntity}, {@link SeasonGroupPlayer},
 * and {@link SeasonGroupPlayerResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link GameSaveMapper}, {@link GameSaveSeasonMapper}, {@link GameSavePlayerMapper},
 * {@link SeasonTournamentMapper}, {@link SeasonTournamentPhaseMapper}, and {@link SeasonPhaseGroupMapper}
 * are used to help with mapping related fields.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveMapper.class, GameSaveSeasonMapper.class, GameSavePlayerMapper.class,
                SeasonTournamentMapper.class, SeasonTournamentPhaseMapper.class, SeasonPhaseGroupMapper.class})
public interface SeasonGroupPlayerMapper {

    /**
     * Maps a {@link SeasonGroupPlayerEntity} to a {@link SeasonGroupPlayer}.
     *
     * @param entity the {@link SeasonGroupPlayerEntity} to be mapped; must not be null
     * @return the mapped {@link SeasonGroupPlayer}
     */
    @Nonnull
    @Named("toModel")
    SeasonGroupPlayer toModel(@Nonnull SeasonGroupPlayerEntity entity);

    /**
     * Maps a {@link SeasonGroupPlayer} to a {@link SeasonGroupPlayerResponse}.
     *
     * @param model the {@link SeasonGroupPlayer} to be mapped; must not be null
     * @return the mapped {@link SeasonGroupPlayerResponse}
     */
    @Nonnull
    @Named("toResponse")
    SeasonGroupPlayerResponse toResponse(@Nonnull SeasonGroupPlayer model);

    /**
     * Maps a {@link SeasonGroupPlayer} to a {@link SeasonGroupPlayerEntity}.
     *
     * @param model the {@link SeasonGroupPlayer} to be mapped; must not be null
     * @return the mapped {@link SeasonGroupPlayerEntity}
     */
    @Nonnull
    @Named("toEntity")
    @Mapping(target = "group.tournament.tournament.id", source = "group.tournamentIntId")
    SeasonGroupPlayerEntity toEntity(@Nonnull SeasonGroupPlayer model);

}
