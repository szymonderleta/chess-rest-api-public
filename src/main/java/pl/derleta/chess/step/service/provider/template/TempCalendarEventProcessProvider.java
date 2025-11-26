package pl.derleta.chess.step.service.provider.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.temp.TempCalendarEventProvider;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service class that provides calendar event processing data for a specific game save.
 * <p>
 * This class implements the {@link DataProvider} interface and retrieves data
 * from the {@link TempTournamentPhaseProvider} to be used in processing steps.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class TempCalendarEventProcessProvider implements DataProvider {

    private final TempCalendarEventProvider provider;

    /**
     * Retrieves data for a processor based on the specified game save identifier.
     *
     * @param gameSaveId the unique identifier of the game save used to fetch relevant data
     * @return a {@code StepDataResult} containing a list of items that implement {@code ModelData}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var items = provider.getAll();
        return new StepDataResult<>(items);
    }

}
