package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.response.game.save.GameSaveMedalResponse;
import pl.derleta.chess.mapper.reference.TrophyMapper;

/**
 * Mapper interface for converting between {@link GameSaveMedalEntity}, {@link GameSaveMedal},
 * and {@link GameSaveMedalResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link TrophyMapper} for nested mappings.
 */
@Mapper(componentModel = "spring",
        uses = {TrophyMapper.class})
public interface GameSaveMedalMapper {

    /**
     * Maps a {@link GameSaveMedalEntity} to a {@link GameSaveMedal}.
     *
     * @param entity the {@link GameSaveMedalEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveMedal}
     */
    @Nonnull
    @Named("toModel")
    GameSaveMedal toModel(@Nonnull GameSaveMedalEntity entity);

    /**
     * Maps a {@link GameSaveMedal} to a {@link GameSaveMedalResponse}.
     *
     * @param model the {@link GameSaveMedal} to be mapped; must not be null
     * @return the mapped {@link GameSaveMedalResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveMedalResponse toResponse(@Nonnull GameSaveMedal model);

    /**
     * Maps a {@link GameSaveMedal} to a {@link GameSaveMedalEntity}.
     *
     * @param model the {@link GameSaveMedal} to be mapped; must not be null
     * @return the mapped {@link GameSaveMedalEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveMedalEntity toEntity(@Nonnull GameSaveMedal model);

}
