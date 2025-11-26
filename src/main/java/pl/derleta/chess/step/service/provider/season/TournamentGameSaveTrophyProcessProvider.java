package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service implementation for processing tournament game save trophies.
 * This class provides methods to retrieve data for processors related to game save trophies.
 */
@Service
@RequiredArgsConstructor
public class TournamentGameSaveTrophyProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveTrophyProvider provider;

    /**
     * Unsupported operation for this provider. This method is not implemented.
     *
     * @param gameSaveId the ID of the game save.
     * @return nothing, as this method always throws an exception.
     * @throws UnsupportedOperationException always thrown to indicate the method is not supported.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor based on the game save ID and additional arguments.
     * Extracts the game save and season tournament ID from the arguments, then fetches the
     * corresponding game save trophy data.
     *
     * @param gameSaveId the ID of the game save.
     * @param args       additional arguments, expected to include a game save object.
     * @return a `StepDataResult` containing the retrieved game save trophy data.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        var gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonTournamentId = gameSave.tournamentId();
        var result = provider.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);
        return new StepDataResult<>(result);
    }

}
