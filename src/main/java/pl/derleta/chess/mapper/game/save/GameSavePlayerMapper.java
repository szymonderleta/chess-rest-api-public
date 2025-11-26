package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.mapper.reference.ChessTitleMapper;
import pl.derleta.chess.mapper.reference.GenderMapper;
import pl.derleta.chess.mapper.reference.nationality.NationalityMapper;
import pl.derleta.chess.mapper.reference.player.PlayerCpuMapper;


/**
 * Mapper interface for converting between {@link GameSavePlayerEntity} and {@link GameSavePlayer}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link NationalityMapper}, {@link GenderMapper}, {@link PlayerCpuMapper}, {@link ChessTitleMapper},
 * and {@link GameSaveRankingGlobalMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {NationalityMapper.class, GenderMapper.class, PlayerCpuMapper.class, ChessTitleMapper.class,
                GameSaveRankingGlobalMapper.class})
public interface GameSavePlayerMapper {

    /**
     * Maps a {@link GameSavePlayerEntity} to a {@link GameSavePlayer}.
     *
     * @param entity the {@link GameSavePlayerEntity} to be mapped; must not be null
     * @return the mapped {@link GameSavePlayer}
     */
    @Nonnull
    @Named("toModel")
    GameSavePlayer toModel(@Nonnull GameSavePlayerEntity entity);

    /**
     * Maps a {@link GameSavePlayer} to a {@link GameSavePlayerEntity}.
     *
     * @param model the {@link GameSavePlayer} to be mapped; must not be null
     * @return the mapped {@link GameSavePlayerEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSavePlayerEntity toEntity(@Nonnull GameSavePlayer model);

}
