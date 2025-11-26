package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;


/**
 * Mapper interface for converting between {@link GameSaveAchievementCounterEntity} and
 * {@link GameSaveAchievementCounter}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface GameSaveAchievementCounterMapper {

    /**
     * Maps a {@link GameSaveAchievementCounterEntity} to a {@link GameSaveAchievementCounter}.
     *
     * @param entity the {@link GameSaveAchievementCounterEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveAchievementCounter}
     */
    @Nonnull
    @Named("toModel")
    @Mapping(target = "gameSaveId", source = "id.gameSaveId")
    @Mapping(target = "achievementId", source = "id.achievementId")
    GameSaveAchievementCounter toModel(@Nonnull GameSaveAchievementCounterEntity entity);

    /**
     * Maps a {@link GameSaveAchievementCounter} to a {@link GameSaveAchievementCounterEntity}.
     *
     * @param model the {@link GameSaveAchievementCounter} to be mapped; must not be null
     * @return the mapped {@link GameSaveAchievementCounterEntity}
     */
    @Nonnull
    @Named("toEntity")
    @Mapping(target = "id.gameSaveId", source = "gameSaveId")
    @Mapping(target = "id.achievementId", source = "achievementId")
    GameSaveAchievementCounterEntity toEntity(@Nonnull GameSaveAchievementCounter model);

}
