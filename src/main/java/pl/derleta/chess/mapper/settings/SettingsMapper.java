package pl.derleta.chess.mapper.settings;

import jakarta.annotation.Nonnull;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.response.settings.SettingsResponse;


/**
 * Mapper interface for converting between {@link Settings} and {@link SettingsResponse}.
 * MapStruct implements this interface to provide mapping functionality.
 * The component model is set to "spring" for integration with the Spring framework.
 * The {@link SettingsGeneralMapper}, {@link SettingsDisplayMapper}, and {@link SettingsSoundMapper}
 * are used to help with mapping related fields.
 */
@Mapper(componentModel = "spring",
        uses = {SettingsGeneralMapper.class,
                SettingsDisplayMapper.class,
                SettingsSoundMapper.class})
public interface SettingsMapper {

    /**
     * Maps a {@link Settings} to a {@link SettingsResponse}.
     *
     * @param model the {@link Settings} to be mapped; must not be null
     * @return the mapped {@link SettingsResponse}
     */
    @Nonnull
    @Named("toResponse")
    SettingsResponse toResponse(@Nonnull Settings model);

}
