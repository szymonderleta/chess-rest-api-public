package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsGeneralMapper;
import pl.derleta.chess.repository.settings.SettingsGeneralRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing general settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsGeneralProviderImpl implements SettingsGeneralProvider {

    /**
     * Repository for accessing and persisting general settings entities.
     */
    @NonNull
    private final SettingsGeneralRepository repository;

    /**
     * Mapper for converting between SettingsGeneralEntity and SettingsGeneral models.
     */
    @NonNull
    private final SettingsGeneralMapper mapper;

    /**
     * Retrieves the general settings for the given game save ID.
     *
     * @param gameSaveId the unique identifier for the game save.
     * @return the general settings model corresponding to the given game save ID.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     * @throws NullPointerException           if no general settings entity is found for the given game save ID.
     */
    @Override
    public SettingsGeneral findById(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entity = repository.findById(gameSaveId).orElse(null);
        if (entity == null) throw new NullPointerException();
        return mapper.toModel(entity);
    }

}
