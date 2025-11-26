package pl.derleta.chess.mapper.reference.player;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuGroupEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuGroup;


/**
 * Mapper interface for converting between {@link PlayerCpuGroupEntity} and {@link PlayerCpuGroup}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface PlayerCpuGroupMapper {

    /**
     * Maps a {@link PlayerCpuGroupEntity} to a {@link PlayerCpuGroup}.
     *
     * @param entity the {@link PlayerCpuGroupEntity} to be mapped; must not be null
     * @return the mapped {@link PlayerCpuGroup}
     */
    @Nonnull
    @Named("toModel")
    PlayerCpuGroup toModel(@Nonnull PlayerCpuGroupEntity entity);

}
