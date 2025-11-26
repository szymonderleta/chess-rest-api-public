package pl.derleta.chess.step.service.provider.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * A service that provides data for processing temporary tournament phases during a tournament process.
 * This class fetches and returns data using an instance of {@code TempTournamentPhaseProvider}.
 * <p>
 * Implements the {@code DataProvider} interface.
 */
@Service
@RequiredArgsConstructor
public class TempTournamentPhaseProcessProvider implements DataProvider {

    private final TempTournamentPhaseProvider provider;

    /**
     * Retrieves the step data for a processor based on the provided game save identifier.
     *
     * @param gameSaveId the unique identifier for the game save used to determine the relevant data
     * @return a {@code StepDataResult} containing a list of items that implement {@code ModelData}, retrieved from the provider
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var items = provider.getAll();
        return new StepDataResult<>(items);
    }

}
