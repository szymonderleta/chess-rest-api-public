package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.ThemeEntity;
import pl.derleta.chess.domain.model.reference.Theme;


/**
 * Mapper interface for converting between {@link ThemeEntity} and {@link Theme}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface ThemeMapper {

    /**
     * Maps a {@link ThemeEntity} to a {@link Theme}.
     *
     * @param entity the {@link ThemeEntity} to be mapped; must not be null
     * @return the mapped {@link Theme}
     */
    @Nonnull
    @Named("toModel")
    Theme toModel(@Nonnull ThemeEntity entity);

    /**
     * Maps a {@link Theme} to a {@link ThemeEntity}.
     *
     * @param model the {@link Theme} to be mapped; must not be null
     * @return the mapped {@link ThemeEntity}
     */
    @Nonnull
    @Named("toEntity")
    ThemeEntity toEntity(@Nonnull Theme model);

}
