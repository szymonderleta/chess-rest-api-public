package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.AwardEntity;
import pl.derleta.chess.domain.model.reference.Award;


/**
 * Mapper interface for converting between {@link AwardEntity} and {@link Award}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface AwardMapper {

    /**
     * Maps an {@link AwardEntity} to an {@link Award}.
     *
     * @param entity the {@link AwardEntity} to be mapped; must not be null
     * @return the mapped {@link Award}
     */
    @Nonnull
    @Named("toModel")
    Award toModel(@Nonnull AwardEntity entity);

}
