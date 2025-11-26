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
 * Service provider responsible for retrieving the current tournament phase for a given game save.
 * Implements the {@link DataProvider} interface to supply data for processors.
 */
@Service
@RequiredArgsConstructor
public class CurrentTournamentPhaseProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentPhaseProvider provider;

    /**
     * This method is not supported for this provider and will always throw an exception.
     *
     * @param gameSaveId the ID of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves the tournament phase for the given game save and additional arguments.
     *
     * @param gameSaveId the ID of the game save
     * @param args additional arguments, expected to include a {@link GameSave} object
     * @return a {@link StepDataResult} containing the tournament phase for the specified phase ID
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        UUID phaseId = gameSave.phaseId();
        var result = provider.findById(phaseId);
        return new StepDataResult<>(result);
    }

}
