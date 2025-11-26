package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.util.StatusUtils.FINISHED_STATUS_ID;


/**
 * Service implementation for providing game save season data.
 * This class interacts with the repository to retrieve and count game save seasons
 * and uses a mapper to convert entities to models.
 */
@Service
@RequiredArgsConstructor
public class GameSaveSeasonProviderImpl implements GameSaveSeasonProvider {

    /**
     * Repository for accessing and managing GameSaveSeason entities.
     */
    @NonNull
    private final GameSaveSeasonRepository repository;

    /**
     * Mapper for converting between GameSaveSeason entities and models.
     */
    @NonNull
    private final GameSaveSeasonMapper mapper;

    /**
     * Retrieves the last ten game save seasons for a given game save ID.
     * Validates the input parameter and maps the retrieved entities to models.
     *
     * @param gameSaveId the ID of the game save to retrieve seasons for
     * @return a list of the last ten GameSaveSeason models
     * @throws IllegalArgumentException if the gameSaveId is null
     */
    @Override
    public List<GameSaveSeason> findLastTenByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var list = repository.findLastTenByGameSaveId(gameSaveId);
        return list.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves the last game save season for a given game save ID.
     * Validates the input parameter and maps the retrieved entity to a model.
     *
     * @param gameSaveId the ID of the game save to retrieve the last season for
     * @return the last GameSaveSeason model
     * @throws IllegalArgumentException if the gameSaveId is null or no season is found
     */
    @Override
    public GameSaveSeason findLastByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var result = repository.findLastByGameSaveId(gameSaveId)
                .orElseThrow(() -> new IllegalArgumentException("No game save season found for ID: %s".formatted(gameSaveId)));
        return mapper.toModel(result);
    }

    /**
     * Counts the number of finished game save seasons for a given game save ID.
     * Validates the input parameter before querying the repository.
     *
     * @param gameSaveId the ID of the game save to count finished seasons for
     * @return the count of finished game save seasons
     * @throws IllegalArgumentException if the gameSaveId is null
     */
    @Override
    public int countFinishedByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        return repository.countByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID);
    }

    /**
     * Retrieves the previous finished game save season for a given game save ID.
     * Validates the input parameter and maps the retrieved entity to a model.
     *
     * @param gameSaveId the ID of the game save to retrieve the previous finished season for
     * @return the previous finished GameSaveSeason model
     * @throws IllegalArgumentException if the gameSaveId is null or no finished season is found
     */
    @Override
    public GameSaveSeason findPreviousByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var result = repository.findLastByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID)
                .orElseThrow(() -> new IllegalArgumentException("No game save season found for ID: %s".formatted(gameSaveId)));
        return mapper.toModel(result);
    }

}
