package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.mapper.reference.TrophyMapper;


/**
 * Mapper interface for converting between {@link GameSaveChessTitleEntity} and {@link GameSaveChessTitle}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link TrophyMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {TrophyMapper.class})
public interface GameSaveChessTitleMapper {

    /**
     * Maps a {@link GameSaveChessTitleEntity} to a {@link GameSaveChessTitle}.
     *
     * @param entity the {@link GameSaveChessTitleEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveChessTitle}
     */
    @Nonnull
    @Named("toModel")
    GameSaveChessTitle toModel(@Nonnull GameSaveChessTitleEntity entity);

    /**
     * Maps a {@link GameSaveChessTitle} to a {@link GameSaveChessTitleEntity}.
     *
     * @param model the {@link GameSaveChessTitle} to be mapped; must not be null
     * @return the mapped {@link GameSaveChessTitleEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveChessTitleEntity toEntity(@Nonnull GameSaveChessTitle model);

}
