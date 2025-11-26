package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.tournament.MedalUtils;

import java.util.UUID;


/**
 * Service provider for processing tournament medal candidates.
 * This class implements the DataProvider interface and provides
 * data related to tournament medal candidates based on the given
 * game save ID and additional arguments.
 */
@Service
@RequiredArgsConstructor
public class TournamentMedalCandidatesProcessProvider implements DataProvider {

    /**
     * Provider for accessing season group player data.
     */
    @NonNull
    private final SeasonGroupPlayerProvider provider;

    /**
     * Provider for accessing season tournament data.
     */
    @NonNull
    private final SeasonTournamentProvider tournamentProvider;

    /**
     * Unsupported operation for this provider. This method is not implemented
     * and will throw an exception if called.
     *
     * @param gameSaveId the unique identifier of the game save
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for processing tournament medal candidates based on the provided
     * game save ID and additional arguments. The method extracts the tournament ID
     * from the arguments, retrieves the tournament details, and fetches the relevant
     * season group player data.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments containing the tournament information
     * @return a StepDataResult containing the list of season group players
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        var tournamentUUID = DataForProcessorUtil.extractSingleGameSaveArg(args).tournamentId();
        var tournament = tournamentProvider.findById(tournamentUUID);
        var phaseIds = MedalUtils.TOURNAMENT_MEDAL_PHASES.get(tournament.tournamentId());
        var result = provider.findByTournamentIdAndContainsPhases(tournamentUUID, phaseIds);
        return new StepDataResult<>(result);
    }

}
