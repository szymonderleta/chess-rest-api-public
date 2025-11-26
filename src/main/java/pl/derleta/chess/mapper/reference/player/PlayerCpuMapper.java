package pl.derleta.chess.mapper.reference.player;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;


/**
 * Mapper interface for converting between {@link PlayerCpuEntity} and {@link PlayerCpu}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link PlayerCpuSubgroupMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {PlayerCpuSubgroupMapper.class})
public interface PlayerCpuMapper {

    /**
     * Maps a {@link PlayerCpuEntity} to a {@link PlayerCpu}.
     *
     * @param entity the {@link PlayerCpuEntity} to be mapped; must not be null
     * @return the mapped {@link PlayerCpu}
     */
    @Nonnull
    @Named("toModel")
    PlayerCpu toModel(@Nonnull PlayerCpuEntity entity);

}
