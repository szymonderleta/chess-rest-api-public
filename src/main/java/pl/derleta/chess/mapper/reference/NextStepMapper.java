package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.model.reference.NextStep;


/**
 * Mapper interface for converting between {@link NextStepEntity} and {@link NextStep}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface NextStepMapper {

    /**
     * Maps a {@link NextStepEntity} to a {@link NextStep}.
     *
     * @param entity the {@link NextStepEntity} to be mapped; must not be null
     * @return the mapped {@link NextStep}
     */
    @Nonnull
    @Named("toModel")
    NextStep toModel(@Nonnull NextStepEntity entity);

}
