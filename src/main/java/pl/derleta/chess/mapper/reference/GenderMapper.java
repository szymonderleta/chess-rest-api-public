package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.model.reference.Gender;


/**
 * Mapper interface for converting between {@link GenderEntity} and {@link Gender}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface GenderMapper {

    /**
     * Maps a {@link GenderEntity} to a {@link Gender}.
     *
     * @param entity the {@link GenderEntity} to be mapped; must not be null
     * @return the mapped {@link Gender}
     */
    @Nonnull
    @Named("toModel")
    Gender toModel(@Nonnull GenderEntity entity);

    /**
     * Maps a {@link Gender} to a {@link GenderEntity}.
     *
     * @param model the {@link Gender} to be mapped; must not be null
     * @return the mapped {@link GenderEntity}
     */
    @Nonnull
    @Named("toEntity")
    GenderEntity toEntity(@Nonnull Gender model);

}
