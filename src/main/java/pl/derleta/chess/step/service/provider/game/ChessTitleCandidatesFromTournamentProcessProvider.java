package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.UUID;


/**
 * Service provider for processing chess title candidates from a tournament.
 * Implements the DataProvider interface to provide data for processors based on tournament types.
 * Uses SeasonGroupPlayerProvider and SeasonTournamentProvider to fetch data.
 */
@Service
@RequiredArgsConstructor
public class ChessTitleCandidatesFromTournamentProcessProvider implements DataProvider {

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
     * Unsupported method for this provider. Throws an exception when called.
     *
     * @param gameSaveId the ID of the game save (not used in this implementation)
     * @throws UnsupportedOperationException always thrown as this method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor based on the tournament type.
     * Determines the tournament type and fetches the appropriate data using the providers.
     *
     * @param gameSaveId the ID of the game save (not used in this implementation)
     * @param args       additional arguments, expected to contain a single game save object
     * @return a StepDataResult containing the data for the processor
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        var gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonTournamentId = gameSave.tournamentId();
        var tournament = tournamentProvider.findById(seasonTournamentId);
        return switch (tournament.tournamentId()) {
            case TournamentUtils.LEAGUE_ID -> new StepDataResult<>(
                    provider.findAllByTournamentId(seasonTournamentId)
            );
            case TournamentUtils.SWISS_NATIONAL_ID, TournamentUtils.SWISS_CONTINENTAL_ID -> new StepDataResult<>(
                    provider.findSwissWinners(seasonTournamentId)
            );
            default -> new StepDataResult<>(
                    provider.findTopPlayer(seasonTournamentId)
            );
        };
    }

}
