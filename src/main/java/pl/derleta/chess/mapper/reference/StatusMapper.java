package pl.derleta.chess.mapper.reference;

import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.reference.Status;


/**
 * Mapper interface for converting between {@link StatusEntity} and {@link Status}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface StatusMapper {

    /**
     * Maps a {@link StatusEntity} to a {@link Status}.
     *
     * @param entity the {@link StatusEntity} to be mapped; must not be null
     * @return the mapped {@link Status}
     */
    @NonNull
    @Named("toModel")
    Status toModel(@NonNull StatusEntity entity);

    /**
     * Maps a {@link Status} to a {@link StatusEntity}.
     *
     * @param model the {@link Status} to be mapped; must not be null
     * @return the mapped {@link StatusEntity}
     */
    @NonNull
    @Named("toEntity")
    StatusEntity toEntity(@NonNull Status model);

}
