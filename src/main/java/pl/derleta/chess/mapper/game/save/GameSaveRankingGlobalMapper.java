package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingGlobalResponse;


/**
 * Mapper interface for converting between {@link GameSaveRankingGlobalEntity},
 * {@link GameSaveRankingGlobal}, and {@link GameSaveRankingGlobalResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSavePlayerMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {GameSavePlayerMapper.class})
public interface GameSaveRankingGlobalMapper {

    /**
     * Maps a {@link GameSaveRankingGlobalEntity} to a {@link GameSaveRankingGlobal}.
     *
     * @param entity the {@link GameSaveRankingGlobalEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingGlobal}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingGlobal toModel(@Nonnull GameSaveRankingGlobalEntity entity);

    /**
     * Maps a {@link GameSaveRankingGlobal} to a {@link GameSaveRankingGlobalResponse}.
     *
     * @param model the {@link GameSaveRankingGlobal} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingGlobalResponse}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingGlobalResponse toResponse(@Nonnull GameSaveRankingGlobal model);

    /**
     * Maps a {@link GameSaveRankingGlobal} to a {@link GameSaveRankingGlobalEntity}.
     *
     * @param model the {@link GameSaveRankingGlobal} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingGlobalEntity}
     */
    @Nonnull
    @Named("")
    GameSaveRankingGlobalEntity toEntity(@Nonnull GameSaveRankingGlobal model);

}
