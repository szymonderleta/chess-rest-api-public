package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingSeasonResponse;


/**
 * Mapper interface for converting between {@link GameSaveRankingSeasonEntity},
 * {@link GameSaveRankingSeason}, and {@link GameSaveRankingSeasonResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link GameSavePlayerMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {GameSavePlayerMapper.class})
public interface GameSaveRankingSeasonMapper {

    /**
     * Maps a {@link GameSaveRankingSeasonEntity} to a {@link GameSaveRankingSeason}.
     *
     * @param entity the {@link GameSaveRankingSeasonEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingSeason}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingSeason toModel(@Nonnull GameSaveRankingSeasonEntity entity);

    /**
     * Maps a {@link GameSaveRankingSeason} to a {@link GameSaveRankingSeasonResponse}.
     *
     * @param model the {@link GameSaveRankingSeason} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingSeasonResponse}
     */
    @Nonnull
    @Named("toModel")
    GameSaveRankingSeasonResponse toResponse(@Nonnull GameSaveRankingSeason model);

    /**
     * Maps a {@link GameSaveRankingSeason} to a {@link GameSaveRankingSeasonEntity}.
     *
     * @param model the {@link GameSaveRankingSeason} to be mapped; must not be null
     * @return the mapped {@link GameSaveRankingSeasonEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveRankingSeasonEntity toEntity(@Nonnull GameSaveRankingSeason model);

}
