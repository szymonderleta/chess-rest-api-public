package pl.derleta.chess.mapper.dbenum.game;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;


/**
 * Mapper interface for converting between {@link GameResultEntity} and {@link GameResult}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface GameResultMapper {

    /**
     * Maps a {@link GameResultEntity} to a {@link GameResult}.
     *
     * @param entity the {@link GameResultEntity} to be mapped; must not be null
     * @return the mapped {@link GameResult}
     */
    @Nonnull
    @Named("toModel")
    GameResult toModel(@Nonnull GameResultEntity entity);

}
