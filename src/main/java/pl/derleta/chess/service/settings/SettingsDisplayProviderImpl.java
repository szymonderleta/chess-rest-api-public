package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsDisplayMapper;
import pl.derleta.chess.repository.settings.SettingsDisplayRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing display settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsDisplayProviderImpl implements SettingsDisplayProvider {

    /**
     * Repository for accessing and persisting display settings entities.
     */
    @NonNull
    private final SettingsDisplayRepository repository;

    /**
     * Mapper for converting between SettingsDisplayEntity and SettingsDisplay models.
     */
    @NonNull
    private final SettingsDisplayMapper mapper;

    /**
     * Retrieves the display settings for the given game save ID.
     *
     * @param gameSaveId the unique identifier for the game save.
     * @return the display settings model corresponding to the given game save ID.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     * @throws NullPointerException           if no display settings entity is found for the given game save ID.
     */
    @Override
    public SettingsDisplay findById(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entity = repository.findById(gameSaveId).orElse(null);
        if (entity == null) throw new NullPointerException();
        return mapper.toModel(entity);
    }

}
