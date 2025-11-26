package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.response.game.save.GameSaveResponse;
import pl.derleta.chess.mapper.reference.StatusMapper;


/**
 * Mapper interface for converting between {@link GameSaveEntity}, {@link GameSave},
 * and {@link GameSaveResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSaveStepMapper} and {@link StatusMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {GameSaveStepMapper.class, StatusMapper.class})
public interface GameSaveMapper {

    /**
     * Maps a {@link GameSaveEntity} to a {@link GameSave}.
     *
     * @param entity the {@link GameSaveEntity} to be mapped; must not be null
     * @return the mapped {@link GameSave}
     */
    @Nonnull
    @Named("toModel")
    GameSave toModel(@Nonnull GameSaveEntity entity);

    /**
     * Maps a {@link GameSave} to a {@link GameSaveResponse}.
     *
     * @param model the {@link GameSave} to be mapped; must not be null
     * @return the mapped {@link GameSaveResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveResponse toResponse(@Nonnull GameSave model);

    /**
     * Maps a {@link GameSave} to a {@link GameSaveEntity}.
     *
     * @param model the {@link GameSave} to be mapped; must not be null
     * @return the mapped {@link GameSaveEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveEntity toEntity(@Nonnull GameSave model);

}
