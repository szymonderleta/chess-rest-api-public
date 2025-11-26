package pl.derleta.chess.step.service.provider.view;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.view.VNationalityCountProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Provides processed data related to nationality counts for use in processing steps.
 * <p>
 * The VNationalityCountProcessorProvider class implements the DataProvider interface
 * and serves as a bridge between the underlying data source and the processing system.
 * It uses the VNationalityCountProvider to fetch nationality count data associated
 * with a specific game save identifier.
 * <p>
 * This service is intended to be integrated as part of a step processing pipeline.
 */
@Service
@RequiredArgsConstructor
public class VNationalityCountProcessProvider implements DataProvider {

    @NonNull
    private final VNationalityCountProvider provider;

    /**
     * Fetches data related to nationality counts for a specific game save ID and wraps it in a
     * StepDataResult container.
     * <p>
     * This method retrieves a list of VNationalityCount objects associated with the provided
     * game save ID by using the countForGameSaveId method in the underlying provider.
     * The resulting data is then encapsulated in a StepDataResult object to be used in further
     * processing steps.
     *
     * @param gameSaveId the unique identifier of the game save for which nationality count data is to be retrieved
     * @return a StepDataResult containing a list of VNationalityCount objects associated with the given game save ID
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(final UUID gameSaveId) {
        var items = provider.countForGameSaveId(gameSaveId);
        return new StepDataResult<>(items);
    }

}
