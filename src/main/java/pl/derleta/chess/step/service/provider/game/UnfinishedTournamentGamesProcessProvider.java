package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing unfinished tournament games.
 * Implements the `DataProvider` interface to provide data for processors.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedTournamentGamesProcessProvider implements DataProvider {

    /**
     * The game provider used to retrieve unfinished games.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * This method is not supported for this provider and will throw an exception if called.
     *
     * @param gameSaveId the UUID of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves unfinished games for a specific game save and tournament.
     *
     * @param gameSaveId the UUID of the game save
     * @param args       additional arguments, expected to include a `GameSave` object
     * @return a `StepDataResult` containing the list of unfinished games
     * @throws IllegalArgumentException if the arguments do not include a valid `GameSave` object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var tournamentId = gameSave.tournamentId();
        var result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);
        return new StepDataResult<>(result);
    }

}
