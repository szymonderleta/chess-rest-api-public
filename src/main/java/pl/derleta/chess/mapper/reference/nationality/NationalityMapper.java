package pl.derleta.chess.mapper.reference.nationality;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;


/**
 * Mapper interface for converting between {@link NationalityEntity} and {@link Nationality}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * It uses {@link RegionMapper} for nested mappings.
 */
@Mapper(componentModel = "spring", uses = {RegionMapper.class})
public interface NationalityMapper {

    /**
     * Maps a {@link NationalityEntity} to a {@link Nationality}.
     *
     * @param entity the {@link NationalityEntity} to be mapped; must not be null
     * @return the mapped {@link Nationality}
     */
    @Nonnull
    @Named("toModel")
    Nationality toModel(@Nonnull NationalityEntity entity);

    /**
     * Maps a {@link Nationality} to a {@link NationalityEntity}.
     *
     * @param model the {@link Nationality} to be mapped; must not be null
     * @return the mapped {@link NationalityEntity}
     */
    @Nonnull
    @Named("toEntity")
    NationalityEntity toEntity(@Nonnull Nationality model);

}
