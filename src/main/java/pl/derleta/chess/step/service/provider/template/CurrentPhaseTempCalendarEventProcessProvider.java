package pl.derleta.chess.step.service.provider.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.temp.TempCalendarEventProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Provider implementation for processing TempCalendarEvent data for the current phase.
 * This class retrieves data related to a specific tournament and phase using the TempCalendarEventProvider.
 */
@Service
@RequiredArgsConstructor
public class CurrentPhaseTempCalendarEventProcessProvider implements DataProvider {

    /**
     * The TempCalendarEventProvider used to fetch TempCalendarEvent data.
     */
    private final TempCalendarEventProvider provider;

    /**
     * This method is not supported for this provider and will throw an UnsupportedOperationException.
     *
     * @param gameSaveId the ID of the game save (not used in this implementation).
     * @return nothing, as this method always throws an exception.
     * @throws UnsupportedOperationException always thrown to indicate the method is not supported.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves TempCalendarEvent data for the specified tournament and phase.
     * Extracts the tournament and phase IDs from the provided GameSave object and fetches the corresponding data.
     *
     * @param gameSaveId the ID of the game save (not used in this implementation).
     * @param args additional arguments, expected to contain a single GameSave object.
     * @return a StepDataResult containing the TempCalendarEvent data for the specified tournament and phase.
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
