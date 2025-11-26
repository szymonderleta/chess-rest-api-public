package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;
import pl.derleta.chess.repository.settings.SettingsKeypassRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing keypass settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsKeypassProviderImpl implements SettingsKeypassProvider {

    /**
     * Repository for accessing and persisting keypass settings entities.
     */
    @NonNull
    private final SettingsKeypassRepository repository;

    /**
     * Mapper for converting between SettingsKeypassEntity and SettingsKeypass models.
     */
    @NonNull
    private final SettingsKeypassMapper mapper;

    /**
     * Retrieves a list of keypass settings for the given game save ID.
     *
     * @param gameSaveId the unique identifier for the game save.
     * @return a list of keypass settings models corresponding to the given game save ID.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Override
    public List<SettingsKeypass> findByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        return repository.findByGameSaveId(gameSaveId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

}
