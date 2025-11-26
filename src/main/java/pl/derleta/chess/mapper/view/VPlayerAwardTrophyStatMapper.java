package pl.derleta.chess.mapper.view;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.view.VPlayerAwardTrophyStatEntity;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;

/**
 * Mapper interface for converting between {@link VPlayerAwardTrophyStatEntity} and {@link VPlayerAwardTrophyStat}.
 * This interface is implemented by MapStruct to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface VPlayerAwardTrophyStatMapper {

    /**
     * Maps a {@link VPlayerAwardTrophyStatEntity} to a {@link VPlayerAwardTrophyStat}.
     * The mapping specifies how fields from the source entity are mapped to the target model.
     *
     * @param entity the {@link VPlayerAwardTrophyStatEntity} to be mapped; must not be null
     * @return the mapped {@link VPlayerAwardTrophyStat}
     */
    @Mapping(target = "gameSaveId", source = "id.gameSaveId")
    @Mapping(target = "seasonId", source = "id.seasonId")
    @Mapping(target = "playerId", source = "id.playerId")
    @Nonnull
    @Named("toModel")
    VPlayerAwardTrophyStat toModel(@Nonnull VPlayerAwardTrophyStatEntity entity);

}
