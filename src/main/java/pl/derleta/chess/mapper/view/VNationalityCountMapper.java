package pl.derleta.chess.mapper.view;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.mapper.reference.nationality.NationalityMapper;

/**
 * Mapper interface for converting between {@link VNationalityCountEntity} and {@link VNationalityCount}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link NationalityMapper} is used to help with mapping related fields.
 */
@Mapper(componentModel = "spring", uses = {NationalityMapper.class})
public interface VNationalityCountMapper {

    /**
     * Maps a {@link VNationalityCountEntity} to a {@link VNationalityCount}.
     *
     * @param entity the {@link VNationalityCountEntity} to be mapped; must not be null
     * @return the mapped {@link VNationalityCount}
     */
    @Nonnull
    @Named("toModel")
    VNationalityCount toModel(@Nonnull VNationalityCountEntity entity);

}
