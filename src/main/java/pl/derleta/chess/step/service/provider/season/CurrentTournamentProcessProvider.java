package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing the current tournament data.
 * Implements the DataProvider interface to provide tournament-related data.
 */
@Service
@RequiredArgsConstructor
public class CurrentTournamentProcessProvider implements DataProvider {

    /**
     * Provider for accessing tournament data.
     */
    @NonNull
    private final SeasonTournamentProvider provider;

    /**
     * Unsupported method for retrieving data for a processor using only a gameSaveId.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return nothing, as this method is not supported
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor using a gameSaveId and additional arguments.
     * Extracts the GameSave object from the arguments, retrieves the tournament ID,
     * and fetches the corresponding tournament data.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to contain a GameSave object
     * @return a StepDataResult containing the tournament data
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        UUID tournamentId = gameSave.tournamentId();
        var result = provider.findById(tournamentId);
        return new StepDataResult<>(result);
    }

}
