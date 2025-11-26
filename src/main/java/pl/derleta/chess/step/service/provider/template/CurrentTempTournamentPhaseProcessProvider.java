package pl.derleta.chess.step.service.provider.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing the current temporary tournament phase.
 * Implements the DataProvider interface to supply data for processors.
 */
@Service
@RequiredArgsConstructor
public class CurrentTempTournamentPhaseProcessProvider implements DataProvider {

    /**
     * Provider for accessing temporary tournament phase data.
     */
    private final TempTournamentPhaseProvider provider;

    /**
     * This method is not supported for this provider and will throw an exception if called.
     *
     * @param gameSaveId the ID of the game save.
     * @return nothing, as this method is unsupported.
     * @throws UnsupportedOperationException always thrown when this method is called.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor based on the provided game save ID and additional arguments.
     * Extracts the tournament ID and phase ID from the game save, retrieves the corresponding
     * temporary tournament phase, and wraps it in a StepDataResult.
     *
     * @param gameSaveId the ID of the game save.
     * @param args       additional arguments, expected to contain a single GameSave object.
     * @return a StepDataResult containing the temporary tournament phase data.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var tournamentId = gameSave.tournamentId();
        var phaseId = gameSave.phaseId();
        var result = provider.findByParams(tournamentId, phaseId);
        return new StepDataResult<>(result);
    }

}
