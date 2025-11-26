package pl.derleta.chess.mapper.dbenum;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.dbenum.KeypassEntity;
import pl.derleta.chess.domain.model.dbenum.Keypass;


/**
 * Mapper interface for converting between {@link KeypassEntity} and {@link Keypass}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface KeypassMapper {

    /**
     * Maps a {@link KeypassEntity} to a {@link Keypass}.
     *
     * @param entity the {@link KeypassEntity} to be mapped; must not be null
     * @return the mapped {@link Keypass}
     */
    @Nonnull
    @Named("toModel")
    Keypass toModel(@Nonnull KeypassEntity entity);

}
