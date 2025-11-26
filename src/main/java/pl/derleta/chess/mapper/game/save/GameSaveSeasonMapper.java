package pl.derleta.chess.mapper.game.save;

import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.mapper.reference.RankingMapper;
import pl.derleta.chess.mapper.reference.StatusMapper;


/**
 * Mapper interface for converting between {@link GameSaveSeasonEntity}, {@link GameSaveSeason},
 * and {@link GameSaveSeasonResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSaveMapper}, {@link StatusMapper}, and {@link RankingMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveMapper.class, StatusMapper.class, RankingMapper.class})
public interface GameSaveSeasonMapper {

    /**
     * Maps a {@link GameSaveSeasonEntity} to a {@link GameSaveSeason}.
     *
     * @param entity the {@link GameSaveSeasonEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveSeason}
     */
    @NonNull
    @Named("toModel")
    GameSaveSeason toModel(@NonNull GameSaveSeasonEntity entity);

    /**
     * Maps a {@link GameSaveSeason} to a {@link GameSaveSeasonResponse}.
     *
     * @param model the {@link GameSaveSeason} to be mapped; must not be null
     * @return the mapped {@link GameSaveSeasonResponse}
     */
    @NonNull
    @Named("toModel")
    GameSaveSeasonResponse toResponse(@NonNull GameSaveSeason model);

    /**
     * Maps a {@link GameSaveSeason} to a {@link GameSaveSeasonEntity}.
     *
     * @param model the {@link GameSaveSeason} to be mapped; must not be null
     * @return the mapped {@link GameSaveSeasonEntity}
     */
    @NonNull
    @Named("toEntity")
    GameSaveSeasonEntity toEntity(@NonNull GameSaveSeason model);

}
