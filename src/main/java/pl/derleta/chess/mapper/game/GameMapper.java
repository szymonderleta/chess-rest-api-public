package pl.derleta.chess.mapper.game;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.reference.GameTypeMapper;
import pl.derleta.chess.mapper.reference.RulesMapper;
import pl.derleta.chess.mapper.reference.StatusMapper;
import pl.derleta.chess.mapper.reference.tournament.TournamentMapper;


/**
 * Mapper interface for converting between {@link GameEntity}, {@link Game}, and {@link GameResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSavePlayerMapper}, {@link StatusMapper}, {@link RulesMapper}, {@link GameTypeMapper},
 * {@link TournamentMapper}, and {@link GameScoreMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {GameSavePlayerMapper.class, StatusMapper.class, RulesMapper.class, GameTypeMapper.class,
                TournamentMapper.class, GameScoreMapper.class})
public interface GameMapper {

    /**
     * Maps a {@link GameEntity} to a {@link Game}.
     *
     * @param entity the {@link GameEntity} to be mapped; must not be null
     * @return the mapped {@link Game}
     */
    @Nonnull
    @Named("toModel")
    @Mapping(target = "whitePlayerScore", source = "whitePlayerScore", qualifiedByName = "toModel")
    @Mapping(target = "blackPlayerScore", source = "blackPlayerScore", qualifiedByName = "toModel")
    Game toModel(@Nonnull GameEntity entity);

    /**
     * Maps a {@link Game} to a {@link GameResponse}.
     *
     * @param model the {@link Game} to be mapped; must not be null
     * @return the mapped {@link GameResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameResponse toResponse(@Nonnull Game model);

    /**
     * Maps a {@link Game} to a {@link GameEntity}.
     *
     * @param model the {@link Game} to be mapped; must not be null
     * @return the mapped {@link GameEntity}
     */
    @Nonnull
    @Named("toEntity")
    @Mapping(target = "whitePlayerScore", source = "whitePlayerScore", qualifiedByName = "toEntity")
    @Mapping(target = "blackPlayerScore", source = "blackPlayerScore", qualifiedByName = "toEntity")
    GameEntity toEntity(@Nonnull Game model);

}
