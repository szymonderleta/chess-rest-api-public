package pl.derleta.chess.mapper.dbenum.game;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;


/**
 * Mapper interface for converting between {@link GameScoreTypeEntity} and {@link GameScoreType}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface GameScoreTypeMapper {

    /**
     * Maps a {@link GameScoreTypeEntity} to a {@link GameScoreType}.
     *
     * @param entity the {@link GameScoreTypeEntity} to be mapped; must not be null
     * @return the mapped {@link GameScoreType}
     */
    @Nonnull
    @Named("toModel")
    GameScoreType toModel(@Nonnull GameScoreTypeEntity entity);

}
