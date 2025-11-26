package pl.derleta.chess.mapper.settings;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.mapper.dbenum.KeypassMapper;

import java.util.UUID;


/**
 * Mapper interface for converting between {@link SettingsKeypassEntity}, {@link SettingsKeypass},
 * {@link SettingsKeypassRequest}, and {@link SettingsKeypassResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link KeypassMapper} is used to help with mapping related fields.
 */
@Mapper(componentModel = "spring", uses = {KeypassMapper.class})
public interface SettingsKeypassMapper {

    /**
     * Maps a {@link SettingsKeypassEntity} to a {@link SettingsKeypass}.
     *
     * @param entity the {@link SettingsKeypassEntity} to be mapped; must not be null
     * @return the mapped {@link SettingsKeypass}
     */
    @Nonnull
    @Named("toModel")
    SettingsKeypass toModel(@Nonnull SettingsKeypassEntity entity);

    /**
     * Maps a {@link SettingsKeypass} to a {@link SettingsKeypassResponse}.
     *
     * @param model the {@link SettingsKeypass} to be mapped; must not be null
     * @return the mapped {@link SettingsKeypassResponse}
     */
    @Nonnull
    @Named("toModel")
    SettingsKeypassResponse toResponse(@Nonnull SettingsKeypass model);

    /**
     * Maps a {@link SettingsKeypassRequest} and a {@link UUID} to a {@link SettingsKeypassEntity}.
     * The {@link UUID} is used to set the game save ID of the resulting entity.
     *
     * @param request    the {@link SettingsKeypassRequest} to be mapped; must not be null
     * @param gameSaveId the {@link UUID} representing the game save ID; must not be null
     * @return the mapped {@link SettingsKeypassEntity}
     */
    @Nonnull
    @Named("toEntity")
    default SettingsKeypassEntity toEntity(@Nonnull SettingsKeypassRequest request, @Nonnull UUID gameSaveId) {
        SettingsKeypassEntity entity = toEntityInternal(request);
        entity.setGameSaveId(gameSaveId);
        return entity;
    }

    /**
     * Maps a {@link SettingsKeypassRequest} to a {@link SettingsKeypassEntity}.
     * This method is used internally to perform the mapping logic.
     *
     * @param request the {@link SettingsKeypassRequest} to be mapped; must not be null
     * @return the mapped {@link SettingsKeypassEntity}
     */
    @Nonnull
    @Named("toEntityInternal")
    SettingsKeypassEntity toEntityInternal(SettingsKeypassRequest request);

}

