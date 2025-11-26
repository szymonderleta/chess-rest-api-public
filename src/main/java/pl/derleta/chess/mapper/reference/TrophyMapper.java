package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;
import pl.derleta.chess.domain.model.reference.Trophy;

/**
 * Mapper interface for converting between {@link TrophyEntity} and {@link Trophy}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface TrophyMapper {

    /**
     * Maps a {@link TrophyEntity} to a {@link Trophy}.
     *
     * @param entity the {@link TrophyEntity} to be mapped; must not be null
     * @return the mapped {@link Trophy}
     */
    @Nonnull
    @Named("toModel")
    Trophy toModel(@Nonnull TrophyEntity entity);

}
