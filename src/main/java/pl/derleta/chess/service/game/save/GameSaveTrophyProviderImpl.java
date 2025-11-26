package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.repository.game.save.GameSaveTrophyRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for managing game save trophies.
 * Provides methods to retrieve and process `GameSaveTrophy` data.
 */
@Service
@RequiredArgsConstructor
public class GameSaveTrophyProviderImpl implements GameSaveTrophyProvider {

    @NonNull
    private final GameSaveTrophyRepository repository;

    @NonNull
    private final GameSaveTrophyMapper mapper;

    /**
     * Retrieves all trophies associated with a specific game save ID.
     *
     * @param gameSaveId the ID of the game save to filter by.
     * @return a list of `GameSaveTrophy` models.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Override
    public List<GameSaveTrophy> findByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entities = repository.findByGameSaveId(gameSaveId);
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves unique trophies (gold trophies) for a specific game save ID.
     *
     * @param gameSaveId the ID of the game save to filter by.
     * @return a list of unique `GameSaveTrophy` models.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Override
    public List<GameSaveTrophy> findUniqueByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        return repository.findGoldsByGameSaveId(gameSaveId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Finds a specific trophy based on game save ID and season tournament ID.
     *
     * @param gameSaveId         the ID of the game save to filter by.
     * @param seasonTournamentId the ID of the season tournament to filter by.
     * @return the matching `GameSaveTrophy` model, or null if no match is found.
     * @throws InvalidQueryParameterException if either parameter is null.
     */
    @Override
    public GameSaveTrophy findByGameSaveIdAndSeasonTournamentId(final UUID gameSaveId, final UUID seasonTournamentId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonTournamentId);
        var result = repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);
        return result.map(mapper::toModel).orElse(null);
    }

}
