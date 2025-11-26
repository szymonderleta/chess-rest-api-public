package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;


/**
 * Mapper interface for converting between {@link GameSaveStepEntity} and {@link GameSaveStep}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface GameSaveStepMapper {

    /**
     * Maps a {@link GameSaveStepEntity} to a {@link GameSaveStep}.
     *
     * @param entity the {@link GameSaveStepEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveStep}
     */
    @Nonnull
    @Named("toModel")
    GameSaveStep toModel(@Nonnull GameSaveStepEntity entity);

    /**
     * Maps a {@link GameSaveStep} to a {@link GameSaveStepEntity}.
     *
     * @param model the {@link GameSaveStep} to be mapped; must not be null
     * @return the mapped {@link GameSaveStepEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveStepEntity toEntity(@Nonnull GameSaveStep model);

}
