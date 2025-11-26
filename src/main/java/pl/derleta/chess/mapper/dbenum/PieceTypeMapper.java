package pl.derleta.chess.mapper.dbenum;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.dbenum.PieceTypeEntity;
import pl.derleta.chess.domain.model.dbenum.PieceType;


/**
 * Mapper interface for converting between {@link PieceTypeEntity} and {@link PieceType}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface PieceTypeMapper {

    /**
     * Maps a {@link PieceTypeEntity} to a {@link PieceType}.
     *
     * @param entity the {@link PieceTypeEntity} to be mapped; must not be null
     * @return the mapped {@link PieceType}
     */
    @Nonnull
    @Named("toModel")
    PieceType toModel(@Nonnull PieceTypeEntity entity);

}
