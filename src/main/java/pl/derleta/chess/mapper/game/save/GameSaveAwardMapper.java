package pl.derleta.chess.mapper.game.save;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.response.game.save.GameSaveAwardResponse;
import pl.derleta.chess.mapper.reference.AwardMapper;


/**
 * Mapper interface for converting between {@link GameSaveAwardEntity}, {@link GameSaveAward},
 * and {@link GameSaveAwardResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link AwardMapper} and {@link GameSavePlayerMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {AwardMapper.class, GameSavePlayerMapper.class})
public interface GameSaveAwardMapper {

    /**
     * Maps a {@link GameSaveAwardEntity} to a {@link GameSaveAward}.
     *
     * @param entity the {@link GameSaveAwardEntity} to be mapped; must not be null
     * @return the mapped {@link GameSaveAward}
     */
    @Nonnull
    @Named("toModel")
    GameSaveAward toModel(@Nonnull GameSaveAwardEntity entity);

    /**
     * Maps a {@link GameSaveAward} to a {@link GameSaveAwardResponse}.
     *
     * @param model the {@link GameSaveAward} to be mapped; must not be null
     * @return the mapped {@link GameSaveAwardResponse}
     */
    @Nonnull
    @Named("toResponse")
    GameSaveAwardResponse toResponse(@Nonnull GameSaveAward model);

    /**
     * Maps a {@link GameSaveAward} to a {@link GameSaveAwardEntity}.
     *
     * @param model the {@link GameSaveAward} to be mapped; must not be null
     * @return the mapped {@link GameSaveAwardEntity}
     */
    @Nonnull
    @Named("toEntity")
    GameSaveAwardEntity toEntity(@Nonnull GameSaveAward model);

}
