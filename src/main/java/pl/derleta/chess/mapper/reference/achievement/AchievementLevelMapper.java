package pl.derleta.chess.mapper.reference.achievement;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementLevelEntity;
import pl.derleta.chess.domain.model.reference.achievement.AchievementLevel;


/**
 * Mapper interface for converting between {@link AchievementLevelEntity} and {@link AchievementLevel}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface AchievementLevelMapper {

    /**
     * Maps an {@link AchievementLevelEntity} to an {@link AchievementLevel}.
     *
     * @param entity the {@link AchievementLevelEntity} to be mapped; must not be null
     * @return the mapped {@link AchievementLevel}
     */
    @Nonnull
    @Named("toModel")
    AchievementLevel toModel(@Nonnull AchievementLevelEntity entity);

}
