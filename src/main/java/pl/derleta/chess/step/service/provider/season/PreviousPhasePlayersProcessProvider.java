package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing players from the previous phase of a tournament.
 * Implements the DataProvider interface to provide data for processors.
 */
@Service
@RequiredArgsConstructor
public class PreviousPhasePlayersProcessProvider implements DataProvider {

    /**
     * Provider for retrieving players associated with a specific phase.
     */
    @NonNull
    private final SeasonGroupPlayerProvider provider;

    /**
     * Provider for retrieving tournament phase details.
     */
    @NonNull
    private final SeasonTournamentPhaseProvider phaseProvider;

    /**
     * Unsupported operation for this provider. This method is not implemented.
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
     * Retrieves data for the processor based on the game save ID and additional arguments.
     * Extracts the current step from the game save, determines the previous phase, and retrieves
     * all players associated with that phase.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to contain a single GameSave object
     * @return a StepDataResult containing the players from the previous phase
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        UUID currentPhase = gameSave.phaseId();
        var phase = phaseProvider.findPreviousPhase(currentPhase);
        UUID phaseId = phase.id();
        var result = provider.findAllByPhaseId(phaseId);
        return new StepDataResult<>(result);
    }

}
