package pl.derleta.chess.domain.model.temp;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.factory.TournamentTestFactory;


class TempTournamentPhaseTest {

    @Test
    void matches_matchingIds_returnsTrue() {
        // Arrange
        var tournament = TournamentTestFactory.createTournament();
        int tournamentId = tournament.id();
        var model = new pl.derleta.chess.domain.model.temp.TempTournamentPhase(
                1,
                tournament,
                5,
                "name",
                "desc",
                1,
                1,
                null,
                1,
                1,
                1.0,
                1,
                false
        );

        // Act
        boolean result = model.matches(5, tournamentId);

        // Assert
        org.assertj.core.api.Assertions.assertThat(result).isTrue();
    }

    @Test
    void matches_nullArgument_returnsFalse() {
        // Arrange
        var tournament = TournamentTestFactory.createTournament();
        var model = new pl.derleta.chess.domain.model.temp.TempTournamentPhase(
                1,
                tournament,
                5,
                "name",
                "desc",
                1,
                1,
                null,
                1,
                1,
                1.0,
                1,
                false
        );

        // Act
        boolean result = model.matches(null, 10);

        // Assert
        org.assertj.core.api.Assertions.assertThat(result).isFalse();
    }

    @Test
    void matches_storedPhaseNull_throwsNullPointerException() {
        // Arrange
        var tournament = TournamentTestFactory.createTournament();
        var modelWithNullPhase = new pl.derleta.chess.domain.model.temp.TempTournamentPhase(
                1,
                tournament,
                null,
                "name",
                "desc",
                1,
                1,
                null,
                1,
                1,
                1.0,
                1,
                false
        );

        // Act / Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> modelWithNullPhase.matches(5, 10))
                .isInstanceOf(NullPointerException.class);
    }

}
