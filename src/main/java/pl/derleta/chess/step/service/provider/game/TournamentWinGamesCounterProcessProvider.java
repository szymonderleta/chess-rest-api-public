package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.CountModelData;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for counting the number of games a player has won in a specific tournament.
 * Implements the DataProvider interface to provide data for processing steps.
 */
@Service
@RequiredArgsConstructor
public class TournamentWinGamesCounterProcessProvider implements DataProvider {

    /**
     * The game provider used to retrieve game-related data.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * This method is not supported for this provider and will always throw an exception.
     *
     * @param gameSaveId the UUID of the game save
     * @return nothing, as this method is unsupported
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves the count of games a player has won in a specific tournament and wraps the result
     * in a StepDataResult object.
     *
     * @param gameSaveId the UUID of the game save
     * @param args       additional arguments, expected to contain a single GameSave object
     * @return a StepDataResult containing a CountModelData object with the count of wins
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a GameSave object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var playerId = gameSave.gameSavePlayerId();
        var tournamentId = gameSave.tournamentId();
        var result = provider.countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId);
        var modelResult = new CountModelData(result); // need to opaque int value
        return new StepDataResult<>(modelResult);
    }

}
