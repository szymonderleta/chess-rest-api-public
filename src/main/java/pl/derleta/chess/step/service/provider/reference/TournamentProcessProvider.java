package pl.derleta.chess.step.service.provider.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.reference.TournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.UUID;


/**
 * Service implementation of {@link DataProvider} designed to provide processing data
 * related to tournaments. This class uses an underlying {@link TournamentProvider}
 * to fetch tournament data and determines whether to return a single tournament
 * or a list of tournaments, based on the number of available tournaments.
 * <p>
 * This service is primarily used in chess-related processes where tournament
 * data is a crucial input for computational or operational tasks.
 */
@Service
@RequiredArgsConstructor
public class TournamentProcessProvider implements DataProvider {

    @NonNull
    private final TournamentProvider provider;

    /**
     * Retrieves data for processing based on the provided game save identifier.
     * If there is only one tournament available, it returns a single result.
     * Otherwise, it returns all available tournaments as a list.
     *
     * @param gameSaveId the unique identifier of the game save for which data is to be fetched
     * @return a {@code StepDataResult} object containing either a single {@code ModelData}
     * or a list of {@code ModelData}
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        var tournaments = provider.getAll();
        if (tournaments.size() == 1) {
            return new StepDataResult<>(tournaments.getFirst());
        } else {
            return new StepDataResult<>(tournaments);
        }
    }

}
