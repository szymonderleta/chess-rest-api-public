package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.mapper.reference.TrophyMapper;


/**
 * Mapper interface for converting between {@link GameSaveHistorySeason} and
 * {@link GameSaveHistorySeasonResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link TrophyMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {TrophyMapper.class})
public interface GameSaveHistorySeasonMapper {

    /**
     * Maps a {@link GameSaveHistorySeason} to a {@link GameSaveHistorySeasonResponse}.
     *
     * @param model the {@link GameSaveHistorySeason} to be mapped; must not be null
     * @return the mapped {@link GameSaveHistorySeasonResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveHistorySeasonResponse toResponse(@Nonnull GameSaveHistorySeason model);

}
