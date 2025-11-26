package pl.derleta.chess.mapper.reference.nationality;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.nationality.RegionEntity;
import pl.derleta.chess.domain.model.reference.nationality.Region;


/**
 * Mapper interface for converting between {@link RegionEntity} and {@link Region}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface RegionMapper {

    /**
     * Maps a {@link RegionEntity} to a {@link Region}.
     *
     * @param entity the {@link RegionEntity} to be mapped; must not be null
     * @return the mapped {@link Region}
     */
    @Nonnull
    @Named("toModel")
    Region toModel(@Nonnull RegionEntity entity);

}
