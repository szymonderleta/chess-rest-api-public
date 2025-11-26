package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * This service provides data to the processing step responsible for updating phase groups
 * in a game save. It interacts with a {@link SeasonPhaseGroupProvider} to retrieve the
 * necessary data based on the phase ID present in the {@link GameSave}'s processing step.
 * <p>
 * This implementation relies on extracting a single {@link GameSave} object from the provided arguments
 * to determine the phase ID and subsequently fetch the associated phase groups.
 * It is designed to operate within the spring-managed service layer.
 */
@Service
@RequiredArgsConstructor
public class UpdatePhaseGroupsProcessProvider implements DataProvider {

    @NonNull
    private final SeasonPhaseGroupProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor using a given game save identifier and additional arguments.
     * The method extracts the {@link GameSave} object from the arguments, retrieves its phase ID,
     * and fetches related data via the provider.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       a variable-length list of additional arguments; must contain exactly one {@link GameSave} instance
     * @return a {@link StepDataResult} containing the data related to the phase ID of the provided game save
     * @throws IllegalArgumentException if the arguments do not contain exactly one {@link GameSave} instance
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var phaseId = gameSave.phaseId();
        var result = provider.findByPhaseId(phaseId);
        return new StepDataResult<>(result);
    }

}
