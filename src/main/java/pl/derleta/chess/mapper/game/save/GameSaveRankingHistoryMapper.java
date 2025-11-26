package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;


/**
 * Mapper interface for converting between {@link GameSaveRankingHistoryEntity},
 * {@link GameSaveRankingHistory}, and {@link GameSaveRankingHistoryResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSavePlayerMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {GameSavePlayerMapper.class})
public interface GameSaveRankingHistoryMapper {

    /**
     * Maps a {@link GameSaveRankingHistoryEntity} to a {@link GameSaveRankingHistory}.
     *
     * @param entity the {@link GameSaveRankingHistoryEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingHistory}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingHistory toModel(@Nonnull GameSaveRankingHistoryEntity entity);

    /**
     * Maps a {@link GameSaveRankingHistory} to a {@link GameSaveRankingHistoryResponse}.
     *
     * @param model the {@link GameSaveRankingHistory} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingHistoryResponse}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingHistoryResponse toResponse(@Nonnull GameSaveRankingHistory model);

    /**
     * Maps a {@link GameSaveRankingHistory} to a {@link GameSaveRankingHistoryEntity}.
     *
     * @param model the {@link GameSaveRankingHistory} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingHistoryEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveRankingHistoryEntity toEntity(@Nonnull GameSaveRankingHistory model);
}
