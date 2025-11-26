package pl.derleta.chess.mapper.game;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.mapper.dbenum.game.GameResultMapper;
import pl.derleta.chess.mapper.dbenum.game.GameScoreTypeMapper;


/**
 * Mapper interface for converting between {@link GameScoreEntity} and {@link GameScore}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameScoreTypeMapper} and {@link GameResultMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {GameScoreTypeMapper.class, GameResultMapper.class})
public interface GameScoreMapper {

    /**
     * Maps a {@link GameScoreEntity} to a {@link GameScore}.
     *
     * @param entity the {@link GameScoreEntity} to be mapped; must not be null
     * @return the mapped {@link GameScore}
     */
    @Nonnull
    @Named("toModel")
    @Mapping(target = "gameId", source = "id.gameId")
    @Mapping(target = "playerId", source = "id.playerId")
    GameScore toModel(@Nonnull GameScoreEntity entity);

    /**
     * Maps a {@link GameScore} to a {@link GameScoreEntity}.
     *
     * @param model the {@link GameScore} to be mapped; must not be null
     * @return the mapped {@link GameScoreEntity}
     */
    @Nonnull
    @Named("toEntity")
    @Mapping(target = "id.gameId", source = "gameId")
    @Mapping(target = "id.playerId", source = "playerId")
    GameScoreEntity toEntity(@Nonnull GameScore model);

}
