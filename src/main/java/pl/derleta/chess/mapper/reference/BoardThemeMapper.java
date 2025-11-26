package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.BoardThemeEntity;
import pl.derleta.chess.domain.model.reference.BoardTheme;


/**
 * Mapper interface for converting between {@link BoardThemeEntity} and {@link BoardTheme}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface BoardThemeMapper {

    /**
     * Maps a {@link BoardThemeEntity} to a {@link BoardTheme}.
     *
     * @param entity the {@link BoardThemeEntity} to be mapped; must not be null
     * @return the mapped {@link BoardTheme}
     */
    @Nonnull
    @Named("toModel")
    BoardTheme toModel(@Nonnull BoardThemeEntity entity);

}
