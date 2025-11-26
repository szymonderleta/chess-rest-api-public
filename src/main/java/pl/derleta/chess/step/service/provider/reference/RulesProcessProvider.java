package pl.derleta.chess.step.service.provider.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.reference.RulesProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} designed to provide processing data
 * related to game rules. This class uses an underlying {@link RulesProvider} to
 * fetch game rules and determines whether to return a single rule or a list of rules,
 * based on the number of results found.
 * <p>
 * This service is primarily used in chess-related computational processes where
 * rule-based decision-making or data retrieval is required.
 */
@Service
@RequiredArgsConstructor
public class RulesProcessProvider implements DataProvider {

    @NonNull
    private final RulesProvider provider;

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
