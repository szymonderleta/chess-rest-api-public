package pl.derleta.chess.mapper.settings;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.entity.settings.SettingsDisplayEntity;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.mapper.reference.ThemeMapper;

import java.util.UUID;


/**
 * Mapper interface for converting between {@link SettingsDisplayEntity}, {@link SettingsDisplay},
 * and {@link SettingsDisplayRequest}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link ThemeMapper} is used to help with mapping related fields.
 */
@Mapper(componentModel = "spring", uses = {ThemeMapper.class})
public interface SettingsDisplayMapper {

    /**
     * Maps a {@link SettingsDisplayEntity} to a {@link SettingsDisplay}.
     *
     * @param entity the {@link SettingsDisplayEntity} to be mapped; must not be null
     * @return the mapped {@link SettingsDisplay}
     */
    @Nonnull
    @Named("toModel")
    SettingsDisplay toModel(@Nonnull SettingsDisplayEntity entity);

    /**
     * Maps a {@link SettingsDisplayRequest} and a {@link UUID} to a {@link SettingsDisplayEntity}.
     * The {@link UUID} is used to set the ID of the resulting entity.
     *
     * @param request    the {@link SettingsDisplayRequest} to be mapped; must not be null
     * @param gameSaveId the {@link UUID} representing the game save ID; must not be null
     * @return the mapped {@link SettingsDisplayEntity}
     */
    @Nonnull
    @Named("toEntity")
    default SettingsDisplayEntity toEntity(@Nonnull SettingsDisplayRequest request, @Nonnull UUID gameSaveId) {
        SettingsDisplayEntity entity = toEntityInternal(request);
        entity.setId(gameSaveId);
        return entity;
    }

    /**
     * Maps a {@link SettingsDisplayRequest} to a {@link SettingsDisplayEntity}.
     * This method is used internally to perform the mapping logic.
     *
     * @param request the {@link SettingsDisplayRequest} to be mapped; must not be null
     * @return the mapped {@link SettingsDisplayEntity}
     */
    @Nonnull
    @Named("toEntityInternal")
    SettingsDisplayEntity toEntityInternal(SettingsDisplayRequest request);

}
