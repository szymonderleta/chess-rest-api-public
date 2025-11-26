package pl.derleta.chess.mapper.season;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.response.season.SeasonPhaseGroupResponse;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.reference.StatusMapper;


/**
 * Mapper interface for converting between {@link SeasonPhaseGroupEntity}, {@link SeasonPhaseGroup},
 * and {@link SeasonPhaseGroupResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link GameSaveMapper}, {@link GameSaveSeasonMapper}, {@link SeasonTournamentMapper},
 * {@link SeasonTournamentPhaseMapper}, and {@link StatusMapper} are used to help with mapping related fields.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveMapper.class, GameSaveSeasonMapper.class, SeasonTournamentMapper.class,
                SeasonTournamentPhaseMapper.class, StatusMapper.class})
public interface SeasonPhaseGroupMapper {

    /**
     * Maps a {@link SeasonPhaseGroupEntity} to a {@link SeasonPhaseGroup}.
     *
     * @param entity the {@link SeasonPhaseGroupEntity} to be mapped; must not be null
     * @return the mapped {@link SeasonPhaseGroup}
     */
    @Nonnull
    @Named("toModel")
    SeasonPhaseGroup toModel(@Nonnull SeasonPhaseGroupEntity entity);

    /**
     * Maps a {@link SeasonPhaseGroup} to a {@link SeasonPhaseGroupResponse}.
     * This method maps the fields of the phase group model to the corresponding fields in the response.
     *
     * @param model the {@link SeasonPhaseGroup} to be mapped; must not be null
     * @return the mapped {@link SeasonPhaseGroupResponse}
     */
    @Nonnull
    @Named("toResponse")
    @Mapping(target = "gameSave", source = "phase.gameSave")
    @Mapping(target = "season", source = "phase.season")
    @Mapping(target = "tournament", source = "phase.tournament")
    @Mapping(target = "phase", source = "phase")
    SeasonPhaseGroupResponse toResponse(@Nonnull SeasonPhaseGroup model);

    /**
     * Maps a {@link SeasonPhaseGroup} to a {@link SeasonPhaseGroupEntity}.
     * This method maps the fields of the phase group model to the corresponding fields in the entity,
     * using qualified mappings for nested objects.
     *
     * @param model the {@link SeasonPhaseGroup} to be mapped; must not be null
     * @return the mapped {@link SeasonPhaseGroupEntity}
     */
    @Nonnull
    @Named("toEntity")
    @Mapping(target = "gameSave", source = "phase.gameSave", qualifiedByName = "toEntity")
    @Mapping(target = "season", source = "phase.season", qualifiedByName = "toEntity")
    @Mapping(target = "tournament", source = "phase.tournament", qualifiedByName = "toEntity")
    @Mapping(target = "phase", source = "phase", qualifiedByName = "toEntity")
    SeasonPhaseGroupEntity toEntity(SeasonPhaseGroup model);

}
