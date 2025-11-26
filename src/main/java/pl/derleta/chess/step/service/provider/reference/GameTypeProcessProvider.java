package pl.derleta.chess.step.service.provider.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.reference.GameTypeProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} that provides processing data related to game types.
 * It fetches data using an underlying {@link GameTypeProvider} and determines whether to return a single
 * type or a list based on the number of results found.
 * <p>
 * This class is part of the chess step service and is used for game-type-related processing
 * during gameplay or game-related operations.
 */
@Service
@RequiredArgsConstructor
public class GameTypeProcessProvider implements DataProvider {

    @NonNull
    private final GameTypeProvider provider;

    /**
     * Retrieves data for processing based on the provided game save identifier.
     * If there is only one item found, it returns a single result. Otherwise,
     * it returns a list of items.
     *
     * @param gameSaveId the unique identifier of the game save for which data is to be fetched
     * @return a {@code StepDataResult} object containing either a single {@code ModelData}
     * or a list of {@code ModelData}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var items = provider.findAll();
        if (items.size() == 1) {
            return new StepDataResult<>(items.getFirst());
        } else {
            return new StepDataResult<>(items);
        }
    }

}
