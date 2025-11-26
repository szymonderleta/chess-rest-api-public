package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing unfinished tournament phases. This class implements the
 * {@code DataProvider} interface and provides data for processors based on game save IDs
 * and associated tournament IDs.
 */
@Service
@RequiredArgsConstructor
public class UnfinishedTournamentPhaseProcessProvider implements DataProvider {

    /**
     * Provider for retrieving unfinished season tournament phases.
     */
    @NonNull
    private final SeasonTournamentPhaseProvider provider;

    /**
     * This method is not supported for this provider and will throw an exception if called.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for processors based on the provided game save ID and additional arguments.
     * Extracts the tournament ID from the game save and fetches unfinished tournament phases
     * using the {@code SeasonTournamentPhaseProvider}.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to include a {@code GameSave} object
     * @return a {@code StepDataResult} containing the list of unfinished tournament phases
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var tournamentId = gameSave.tournamentId();
        var result = provider.findUnfinishedByGameSaveIdAndTournamentId(gameSaveId, tournamentId);
        return new StepDataResult<>(result);
    }

}
