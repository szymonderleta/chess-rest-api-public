package pl.derleta.chess.mapper.view;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;

/**
 * Mapper interface for converting between {@link VAchievementProgressEntity}, {@link VAchievementProgress},
 * and {@link VAchievementProgressResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface VAchievementProgressMapper {

    /**
     * Maps a {@link VAchievementProgressEntity} to a {@link VAchievementProgress}.
     *
     * @param entity the {@link VAchievementProgressEntity} to be mapped; must not be null
     * @return the mapped {@link VAchievementProgress}
     */
    @Nonnull
    @Named("toModel")
    VAchievementProgress toModel(@Nonnull VAchievementProgressEntity entity);

    /**
     * Maps a {@link VAchievementProgress} to a {@link VAchievementProgressResponse}.
     *
     * @param model the {@link VAchievementProgress} to be mapped; must not be null
     * @return the mapped {@link VAchievementProgressResponse}
     */
    @Nonnull
    @Named("toModel")
    VAchievementProgressResponse toResponse(@Nonnull VAchievementProgress model);

}
