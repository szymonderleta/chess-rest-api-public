package pl.derleta.chess.step.service.provider.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.reference.ChessTitleProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service class responsible for providing chess title data for processing.
 * Implements the {@link DataProvider} interface.
 * <p>
 * This class uses a {@link ChessTitleProvider} to fetch chess title data
 * and wraps it into a {@link StepDataResult} for further processing.
 * <p>
 * The behavior depends on the number of items returned by the provider:
 * - If there is exactly one item, it creates a StepDataResult with a single item.
 * - Otherwise, it creates a StepDataResult with the entire list of items.
 */
@Service
@RequiredArgsConstructor
public class ChessTitleProcessProvider implements DataProvider {

    /**
     * The provider used to fetch chess title data.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final ChessTitleProvider provider;

    /**
     * Retrieves chess title data for processing based on the given game save ID.
     *
     * @param gameSaveId The unique identifier of the game save.
     * @return A {@link StepDataResult} containing the chess title data.
     * If there is exactly one item, the result contains that single item.
     * Otherwise, the result contains the entire list of items.
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var items = provider.getAll();
        if (items.size() == 1) {
            return new StepDataResult<>(items.getFirst());
        } else {
            return new StepDataResult<>(items);
        }
    }
}
