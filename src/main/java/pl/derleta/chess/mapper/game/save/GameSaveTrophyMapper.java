package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.response.game.save.GameSaveTrophyResponse;
import pl.derleta.chess.mapper.reference.TrophyMapper;

/**
 * Mapper interface for converting between {@link GameSaveTrophyEntity}, {@link GameSaveTrophy},
 * and {@link GameSaveTrophyResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link TrophyMapper} and {@link GameSaveSeasonMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {TrophyMapper.class, GameSaveSeasonMapper.class})
public interface GameSaveTrophyMapper {

    /**
     * Maps a {@link GameSaveTrophyEntity} to a {@link GameSaveTrophy}.
     *
     * @param entity the {@link GameSaveTrophyEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveTrophy}
     */
    @Nonnull
    @Named("toModel")
    GameSaveTrophy toModel(@Nonnull GameSaveTrophyEntity entity);

    /**
     * Maps a {@link GameSaveTrophy} to a {@link GameSaveTrophyResponse}.
     *
     * @param entity the {@link GameSaveTrophy} to be mapped; must not be null
     * @return the mapped {@link GameSaveTrophyResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveTrophyResponse toResponse(@Nonnull GameSaveTrophy entity);

    /**
     * Maps a {@link GameSaveTrophy} to a {@link GameSaveTrophyEntity}.
     *
     * @param model the {@link GameSaveTrophy} to be mapped; must not be null
     * @return the mapped {@link GameSaveTrophyEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveTrophyEntity toEntity(@Nonnull GameSaveTrophy model);

}
