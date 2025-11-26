package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing event group players.
 * <p>
 * This class implements the {@code DataProvider} interface and provides data
 * for processors related to event group players. It uses the {@code SeasonGroupPlayerProvider}
 * to fetch data based on the phase ID of a game save.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class EventGroupPlayersProcessProvider implements DataProvider {

    /**
     * Provider for fetching season group players by phase ID.
     */
    @NonNull
    private final SeasonGroupPlayerProvider provider;

    /**
     * Unsupported operation for this provider.
     * <p>
     * This method is not implemented and will always throw an
     * {@code UnsupportedOperationException}.
     * </p>
     *
     * @param gameSaveId the ID of the game save
     * @throws UnsupportedOperationException always thrown as this method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor based on the provided game save and arguments.
     * <p>
     * This method extracts the {@code GameSave} object from the provided arguments,
     * retrieves the phase ID from the game save step, and fetches the corresponding
     * season group players using the {@code SeasonGroupPlayerProvider}.
     * </p>
     *
     * @param gameSaveId the ID of the game save
     * @param args       additional arguments, expected to contain a single {@code GameSave} object
     * @return a {@code StepDataResult} containing the list of season group players
     * @throws IllegalArgumentException if the arguments do not contain a valid {@code GameSave} object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        UUID phaseId = gameSave.phaseId();
        var result = provider.findAllByPhaseId(phaseId);
        return new StepDataResult<>(result);
    }

}
