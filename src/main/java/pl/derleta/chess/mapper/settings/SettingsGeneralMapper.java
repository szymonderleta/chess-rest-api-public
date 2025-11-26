package pl.derleta.chess.mapper.settings;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.mapper.reference.DifficultyMapper;

import java.util.UUID;


/**
 * Mapper interface for converting between {@link SettingsGeneralEntity}, {@link SettingsGeneral},
 * and {@link SettingsGeneralRequest}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link DifficultyMapper} is used to help with mapping related fields.
 */
@Mapper(componentModel = "spring", uses = {DifficultyMapper.class})
public interface SettingsGeneralMapper {

    /**
     * Maps a {@link SettingsGeneralEntity} to a {@link SettingsGeneral}.
     *
     * @param entity the {@link SettingsGeneralEntity} to be mapped; must not be null
     * @return the mapped {@link SettingsGeneral}
     */
    @Nonnull
    @Named("toModel")
    SettingsGeneral toModel(@Nonnull SettingsGeneralEntity entity);

    /**
     * Maps a {@link SettingsGeneralRequest} and a {@link UUID} to a {@link SettingsGeneralEntity}.
     * The {@link UUID} is used to set the ID of the resulting entity.
     *
     * @param request    the {@link SettingsGeneralRequest} to be mapped; must not be null
     * @param gameSaveId the {@link UUID} representing the game save ID; must not be null
     * @return the mapped {@link SettingsGeneralEntity}
     */
    @Nonnull
    @Named("toEntity")
    default SettingsGeneralEntity toEntity(@Nonnull SettingsGeneralRequest request, @Nonnull UUID gameSaveId) {
        SettingsGeneralEntity entity = toEntityInternal(request);
        entity.setId(gameSaveId);
        return entity;
    }

    /**
     * Maps a {@link SettingsGeneralRequest} to a {@link SettingsGeneralEntity}.
     * This method is used internally to perform the mapping logic.
     *
     * @param request the {@link SettingsGeneralRequest} to be mapped; must not be null
     * @return the mapped {@link SettingsGeneralEntity}
     */
    @Nonnull
    @Named("toEntityInternal")
    SettingsGeneralEntity toEntityInternal(SettingsGeneralRequest request);

}
