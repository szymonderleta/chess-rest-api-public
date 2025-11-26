package pl.derleta.chess.mapper.settings;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;

import java.util.UUID;


/**
 * Mapper interface for converting between {@link SettingsSoundEntity}, {@link SettingsSound},
 * and {@link SettingsSoundRequest}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 */
@Mapper(componentModel = "spring")
public interface SettingsSoundMapper {

    /**
     * Maps a {@link SettingsSoundEntity} to a {@link SettingsSound}.
     *
     * @param entity the {@link SettingsSoundEntity} to be mapped; must not be null
     * @return the mapped {@link SettingsSound}
     */
    @Nonnull
    @Named("toModel")
    SettingsSound toModel(@Nonnull SettingsSoundEntity entity);

    /**
     * Maps a {@link SettingsSoundRequest} and a {@link UUID} to a {@link SettingsSoundEntity}.
     * The {@link UUID} is used to set the ID of the resulting entity.
     *
     * @param request    the {@link SettingsSoundRequest} to be mapped; must not be null
     * @param gameSaveId the {@link UUID} representing the game save ID; must not be null
     * @return the mapped {@link SettingsSoundEntity}
     */
    @Nonnull
    @Named("toEntity")
    default SettingsSoundEntity toEntity(@Nonnull SettingsSoundRequest request, @Nonnull UUID gameSaveId) {
        SettingsSoundEntity entity = toEntityInternal(request);
        entity.setId(gameSaveId);
        return entity;
    }

    /**
     * Maps a {@link SettingsSoundRequest} to a {@link SettingsSoundEntity}.
     * This method is used internally to perform the mapping logic.
     *
     * @param request the {@link SettingsSoundRequest} to be mapped; must not be null
     * @return the mapped {@link SettingsSoundEntity}
     */
    @Nonnull
    @Named("toEntityInternal")
    SettingsSoundEntity toEntityInternal(SettingsSoundRequest request);
}
