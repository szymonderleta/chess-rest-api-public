package pl.derleta.chess.mapper.reference.achievement;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;


/**
 * Mapper interface for converting between {@link AchievementEntity} and {@link Achievement}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link AchievementLevelMapper} and {@link AchievementTypeMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {AchievementLevelMapper.class, AchievementTypeMapper.class})
public interface AchievementMapper {

    /**
     * Maps an {@link AchievementEntity} to an {@link Achievement}.
     *
     * @param entity the {@link AchievementEntity} to be mapped; must not be null
     * @return the mapped {@link Achievement}
     */
    @Nonnull
    @Named("toModel")
    Achievement toModel(@Nonnull AchievementEntity entity);

}
