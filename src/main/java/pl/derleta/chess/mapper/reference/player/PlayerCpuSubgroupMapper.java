package pl.derleta.chess.mapper.reference.player;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuSubgroupEntity;
import pl.derleta.chess.domain.model.reference.player.PlayerCpuSubgroup;


/**
 * Mapper interface for converting between {@link PlayerCpuSubgroupEntity} and {@link PlayerCpuSubgroup}.
 * This interface is implemented by MapStruct to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link PlayerCpuGroupMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {PlayerCpuGroupMapper.class})
public interface PlayerCpuSubgroupMapper {

    /**
     * Maps a {@link PlayerCpuSubgroupEntity} to a {@link PlayerCpuSubgroup}.
     *
     * @param entity the {@link PlayerCpuSubgroupEntity} to be mapped; must not be null
     * @return the mapped {@link PlayerCpuSubgroup}
     */
    @Nonnull
    @Named("toModel")
    PlayerCpuSubgroup toModel(@Nonnull PlayerCpuSubgroupEntity entity);

}
