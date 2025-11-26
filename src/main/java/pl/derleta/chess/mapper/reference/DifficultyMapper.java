package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.DifficultyEntity;
import pl.derleta.chess.domain.model.reference.Difficulty;


/**
 * Mapper interface for converting between {@link DifficultyEntity} and {@link Difficulty}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface DifficultyMapper {

    /**
     * Maps a {@link DifficultyEntity} to a {@link Difficulty}.
     *
     * @param entity the {@link DifficultyEntity} to be mapped; must not be null
     * @return the mapped {@link Difficulty}
     */
    @Nonnull
    @Named("toModel")
    Difficulty toModel(@Nonnull DifficultyEntity entity);

    /**
     * Maps a {@link Difficulty} to a {@link DifficultyEntity}.
     *
     * @param model the {@link Difficulty} to be mapped; must not be null
     * @return the mapped {@link DifficultyEntity}
     */
    @Nonnull
    @Named("toEntity")
    DifficultyEntity toEntity(@Nonnull Difficulty model);

}
