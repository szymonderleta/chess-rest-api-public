package pl.derleta.chess.factory;

import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

public class TempTournamentPhaseTestFactory {

    public static TempTournamentPhase createTempTournamentPhase() {
        Tournament tournament = TournamentTestFactory.createTournament();
        return new TempTournamentPhase(
                1,
                tournament,
                10,
                "Test Phase",
                "Description of test phase",
                2,
                4,
                createPhaseType(),
                1,
                0,
                1.0,
                1,
                false
        );
    }

    public static TempTournamentPhase createTempTournamentPhaseWithPhaseId(Integer phaseId) {
        Tournament tournament = TournamentTestFactory.createTournament();
        return new TempTournamentPhase(
                phaseId,
                tournament,
                phaseId,
                "Test Phase",
                "Description of test phase",
                2,
                4,
                createPhaseType(),
                1,
                0,
                1.0,
                1,
                false
        );
    }

    public static TempTournamentPhase createTempTournamentPhaseWithIds(Integer tournamentId, Integer phaseId) {
        Tournament tournament = TournamentTestFactory.createTournament(tournamentId);
        return new TempTournamentPhase(
                phaseId,
                tournament,
                phaseId,
                "Test Phase",
                "Description of test phase",
                2,
                4,
                createPhaseType(),
                1,
                0,
                1.0,
                1,
                false
        );
    }

    public static TempTournamentPhase createTempTournamentPhaseWithPromotions(int tournamentId, int phaseId, int promotionPosition, int degradationPosition) {
        Tournament tournament = TournamentTestFactory.createTournament(tournamentId);
        return new TempTournamentPhase(
                phaseId * tournamentId,
                tournament,
                phaseId,
                "Test Phase",
                "Description of test phase",
                10,
                8,
                createPhaseType(),
                promotionPosition,
                degradationPosition,
                1.0,
                1,
                false
        );
    }

    public static TempTournamentPhase createTempTournamentPhaseWithPhaseIdAndGroupParams(int phaseId, int groupSize, int groupsCount) {
        Tournament tournament = TournamentTestFactory.createTournament();
        return new TempTournamentPhase(
                phaseId,
                tournament,
                phaseId,
                "Test Phase",
                "Description of test phase",
                groupsCount,
                groupSize,
                createPhaseType(),
                1,
                0,
                1.0,
                1,
                false
        );
    }

    public static TempTournamentPhase createTempTournamentPhaseWithId999() {
        Tournament tournament = TournamentTestFactory.createTournamentWithId999();
        return new TempTournamentPhase(
                999,
                tournament,
                10,
                "Test Phase",
                "Description of test phase",
                2,
                4,
                createPhaseType(),
                1,
                0,
                1.0,
                1,
                false
        );
    }

    public static PhaseType createPhaseType() {
        return new PhaseType(1, "Test Phase Type", "Description of test phase type");
    }

}
