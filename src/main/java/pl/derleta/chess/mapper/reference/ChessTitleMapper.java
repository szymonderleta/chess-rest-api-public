package pl.derleta.chess.mapper.reference;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;
import pl.derleta.chess.domain.model.reference.ChessTitle;


/**
 * Mapper interface for converting between {@link ChessTitleEntity} and {@link ChessTitle}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface ChessTitleMapper {

    /**
     * Maps a {@link ChessTitleEntity} to a {@link ChessTitle}.
     *
     * @param entity the {@link ChessTitleEntity} to be mapped; must not be null
     * @return the mapped {@link ChessTitle}
     */
    @Nonnull
    @Named("toModel")
    ChessTitle toModel(@Nonnull ChessTitleEntity entity);

}
