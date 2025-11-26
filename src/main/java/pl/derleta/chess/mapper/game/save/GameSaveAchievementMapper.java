package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.mapper.reference.achievement.AchievementMapper;


/**
 * Mapper interface for converting between {@link GameSaveAchievementEntity}, {@link GameSaveAchievement},
 * and {@link GameSaveAchievementResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link AchievementMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {AchievementMapper.class})
public interface GameSaveAchievementMapper {

    /**
     * Maps a {@link GameSaveAchievementEntity} to a {@link GameSaveAchievement}.
     *
     * @param entity the {@link GameSaveAchievementEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveAchievement}
     */
    @Nonnull
    @Named("toModel")
    @Mapping(target = "gameSaveId", source = "id.gameSaveId")
    GameSaveAchievement toModel(@Nonnull GameSaveAchievementEntity entity);

    /**
     * Maps a {@link GameSaveAchievementEntity} to a {@link GameSaveAchievementResponse}.
     *
     * @param entity the {@link GameSaveAchievementEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveAchievementResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveAchievementResponse toResponse(@Nonnull GameSaveAchievement entity);

    /**
     * Maps a {@link GameSaveAchievement} to a {@link GameSaveAchievementEntity}.
     *
     * @param model the {@link GameSaveAchievement} to be mapped; must not be null
     * @return the mapped {@link GameSaveAchievementEntity}
     */
    @Nonnull
    @Named("toModel")
    @Mapping(target = "id.gameSaveId", source = "gameSaveId")
    @Mapping(target = "id.achievementId", source = "achievement.id")
    GameSaveAchievementEntity toEntity(@Nonnull GameSaveAchievement model);

}
