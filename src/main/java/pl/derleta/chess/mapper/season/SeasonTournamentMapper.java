package pl.derleta.chess.mapper.season;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.response.season.SeasonTournamentResponse;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.reference.StatusMapper;
import pl.derleta.chess.mapper.reference.tournament.TournamentMapper;


/**
 * Mapper interface for converting between {@link SeasonTournamentEntity}, {@link SeasonTournament},
 * and {@link SeasonTournamentResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link GameSaveMapper}, {@link GameSaveSeasonMapper}, {@link TournamentMapper}, and {@link StatusMapper}
 * are used to help with mapping related fields.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveMapper.class, GameSaveSeasonMapper.class, TournamentMapper.class, StatusMapper.class})
public interface SeasonTournamentMapper {

    /**
     * Maps a {@link SeasonTournamentEntity} to a {@link SeasonTournament}.
     *
     * @param entity the {@link SeasonTournamentEntity} to be mapped; must not be null
     * @return the mapped {@link SeasonTournament}
     */
    @Nonnull
    @Named("toModel")
    SeasonTournament toModel(@Nonnull SeasonTournamentEntity entity);

    /**
     * Maps a {@link SeasonTournament} to a {@link SeasonTournamentResponse}.
     *
     * @param model the {@link SeasonTournament} to be mapped; must not be null
     * @return the mapped {@link SeasonTournamentResponse}
     */
    @Nonnull
    @Named("toResponse")
    SeasonTournamentResponse toResponse(@Nonnull SeasonTournament model);

    /**
     * Maps a {@link SeasonTournament} to a {@link SeasonTournamentEntity}.
     *
     * @param model the {@link SeasonTournament} to be mapped; must not be null
     * @return the mapped {@link SeasonTournamentEntity}
     */
    @NonNull
    @Named("toEntity")
    SeasonTournamentEntity toEntity(@NonNull SeasonTournament model);

}
