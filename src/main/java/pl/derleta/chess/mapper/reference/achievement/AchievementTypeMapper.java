package pl.derleta.chess.mapper.reference.achievement;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementTypeEntity;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;


/**
 * Mapper interface for converting between {@link AchievementTypeEntity}, {@link AchievementType},
 * and {@link AchievementTypeResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface AchievementTypeMapper {

    /**
     * Maps an {@link AchievementTypeEntity} to an {@link AchievementType}.
     *
     * @param entity the {@link AchievementTypeEntity} to be mapped; must not be null
     * @return the mapped {@link AchievementType}
     */
    @Nonnull
    @Named("toModel")
    AchievementType toModel(@Nonnull AchievementTypeEntity entity);

    /**
     * Maps an {@link AchievementType} to an {@link AchievementTypeResponse}.
     *
     * @param model the {@link AchievementType} to be mapped; must not be null
     * @return the mapped {@link AchievementTypeResponse}
     */
    @Nonnull
    @Named("toResponse")
    AchievementTypeResponse toResponse(@Nonnull AchievementType model);

}
