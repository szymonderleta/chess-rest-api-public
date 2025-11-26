package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.NationalityTestFactory;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.factory.TempTournamentPhaseTestFactory;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChessTitlesUtilTest {

    @Test
    void getNewSeasonChessTitles_eligiblePlayers_titlesAssigned() {
        // Arrange
        var malePlayer = new GameSavePlayer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                200L,
                "Test First Name",
                "Test Last Name",
                "Test Nickname",
                PlayerTestFactory.createGenderMale(),
                NationalityTestFactory.createNationality(),
                java.sql.Date.valueOf("1993-01-01"),
                32,
                true,
                null,
                List.of(),
                null,
                null,
                null
        );
        var maleRanking = new GameSaveRankingSeason(
                UUID.randomUUID(),
                malePlayer.gameSaveId(),
                2025,
                malePlayer,
                1,
                10, 500, 3, 5, 0.75f, 15, 5, 5,
                null, null
        );

        var femalePlayer = new GameSavePlayer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                201L,
                "Test First Name",
                "Test Last Name",
                "Test Nickname",
                PlayerTestFactory.createGenderFemale(),
                NationalityTestFactory.createNationality(),
                java.sql.Date.valueOf("1993-01-01"),
                32,
                true,
                null,
                List.of(),
                null,
                null,
                null
        );
        var femaleRanking = new GameSaveRankingSeason(
                UUID.randomUUID(),
                femalePlayer.gameSaveId(),
                2025,
                femalePlayer,
                1,
                10, 500, 3, 5, 0.75f, 15, 5, 5,
                null, null
        );

        List<GameSaveRankingSeason> ranking = List.of(maleRanking, femaleRanking);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewSeasonChessTitles(ranking);

        // Assert
        assertThat(result)
                .extracting(t -> t.chessTitle().id())
                .contains(ChessTitlesUtil.GRANDMASTER.id(), ChessTitlesUtil.WOMEN_GRANDMASTER.id(), ChessTitlesUtil.BEST_RANK_PLAYER.id());
    }

    @Test
    void getNewSeasonChessTitles_playerAlreadyHasTitle_titleNotAssigned() {
        // Arrange
        ChessTitle gm = ChessTitlesUtil.GRANDMASTER;
        var malePlayer = PlayerTestFactory.createGameSavePlayerHumanMale();
        var playerWithTitle = new GameSaveRankingSeason(
                UUID.randomUUID(),
                malePlayer.gameSaveId(),
                2025,
                new GameSavePlayer(
                        malePlayer.id(),
                        malePlayer.gameSaveId(),
                        malePlayer.playerId(),
                        malePlayer.firstName(),
                        malePlayer.lastName(),
                        malePlayer.nickName(),
                        malePlayer.gender(),
                        malePlayer.nationality(),
                        malePlayer.birthDate(),
                        malePlayer.gameAge(),
                        malePlayer.isHuman(),
                        malePlayer.cpu(),
                        List.of(gm),
                        malePlayer.rankingGlobal(),
                        malePlayer.createdAt(),
                        malePlayer.updatedAt()
                ),
                1, 10, 500, 3, 5, 0.75f, 15, 5, 5,
                null, null
        );

        List<GameSaveRankingSeason> ranking = List.of(playerWithTitle);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewSeasonChessTitles(ranking);

        // Assert
        assertThat(result).noneMatch(t -> t.chessTitle().id().equals(gm.id()));
    }

    @Test
    void getNewSeasonChessTitles_noEligiblePlayers_noTitlesAssigned() {
        // Arrange
        var malePlayer = PlayerTestFactory.createGameSavePlayerHumanMale();
        var maleRanking = new GameSaveRankingSeason(
                UUID.randomUUID(),
                malePlayer.gameSaveId(),
                2025,
                malePlayer,
                999,
                10, 500, 3, 5, 0.75f, 15, 5, 5,
                null, null
        );

        List<GameSaveRankingSeason> ranking = List.of(maleRanking);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewSeasonChessTitles(ranking);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void getNewTournamentChessTitles_leagueId_returnsLeagueTitles() {
        // Arrange
        int phaseId = 1;
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.LEAGUE_ID, phaseId);
        var tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPromotions(TournamentUtils.LEAGUE_ID, phaseId, 5, 10);
        List<SeasonGroupPlayer> candidates = List.of(candidate);
        List<TempTournamentPhase> phases = List.of(tempPhase);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, phases);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.getPromotedTitle(phaseId));
    }

    @Test
    void getNewTournamentChessTitles_worldCupId_returnsWorldChampionTitle() {
        // Arrange
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.WORLD_CUP_ID, 1);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.WORLD_CHAMPION);
    }

    @Test
    void getNewTournamentChessTitles_swissNationalId_returnsNationalMasterTitle() {
        // Arrange
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.SWISS_NATIONAL_ID, 1);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.NATIONAL_MASTER);
    }

    @Test
    void getNewTournamentChessTitles_swissContinentalId_returnsContinentalChampionTitle() {
        // Arrange
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.SWISS_CONTINENTAL_ID, 1);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.CONTINENTAL_CHAMPION);
    }

    @Test
    void getNewTournamentChessTitles_mastersId_returnsMasterOfPuppetsTitle() {
        // Arrange
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.MASTERS_ID, 1);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.MASTER_OF_PUPPETS);
    }

    @Test
    void getNewTournamentChessTitles_unknownTournamentId_returnsTournamentMasterTitle() {
        // Arrange
        int unknownId = 9999;
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(unknownId, 1);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.TOURNAMENT_MASTER);
    }

    @Test
    void getNewTournamentChessTitles_emptyCandidates_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getNewTournamentChessTitles(candidates, List.of());

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    void getGameSaveChessTitles_variousCandidates_titlesAssignedCorrectly() {
        // Arrange
        ChessTitle testTitle = new ChessTitle(99, "Test Title", "TT", "Test Description");
        SeasonGroupPlayer candidate1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer candidate2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        List<SeasonGroupPlayer> candidates = List.of(candidate1, candidate2);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getGameSaveChessTitles(candidates, testTitle);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(t -> t.chessTitle().equals(testTitle));
        assertThat(result).extracting(GameSaveChessTitle::playerId)
                .containsExactlyInAnyOrder(candidate1.playerId(), candidate2.playerId());
    }

    @Test
    void getGameSaveChessTitles_emptyCandidates_returnsEmptyList() {
        // Arrange
        ChessTitle testTitle = new ChessTitle(99, "Test Title", "TT", "Test Description");
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getGameSaveChessTitles(candidates, testTitle);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void getGameSaveChessTitles_nullTitleCandidates_returnsEmptyList() {
        // Arrange
        ChessTitle testTitle = new ChessTitle(99, "Test Title", "TT", "Test Description");

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getGameSaveChessTitles(null, testTitle);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getGameSaveChessTitles_nullChessTitle_throwsException() {
        // Arrange
        SeasonGroupPlayer candidate = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        List<SeasonGroupPlayer> candidates = List.of(candidate);

        // Act & Assert
        assertThatThrownBy(() -> ChessTitlesUtil.getGameSaveChessTitles(candidates, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void getLeagueTitles_emptyCandidates_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();
        List<TempTournamentPhase> phases = List.of();

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getLeagueTitles(candidates, phases);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void getLeagueTitles_promotionCandidate_titleAssigned() {
        // Arrange
        int phaseId = 5;
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithPositionAndPhaseId(UUID.randomUUID(), 1L, phaseId, 3);
        var tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPromotions(TournamentUtils.LEAGUE_ID, phaseId, 5, 10);
        List<SeasonGroupPlayer> candidates = List.of(candidate);
        List<TempTournamentPhase> phases = List.of(tempPhase);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getLeagueTitles(candidates, phases);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.getPromotedTitle(phaseId));
    }

    @Test
    void getLeagueTitles_degradationCandidate_titleAssigned() {
        // Arrange
        int phaseId = 3;
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithPositionAndPhaseId(UUID.randomUUID(), 1L, phaseId, 11);
        var tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPromotions(TournamentUtils.LEAGUE_ID, phaseId, 5, 10);
        List<SeasonGroupPlayer> candidates = List.of(candidate);
        List<TempTournamentPhase> phases = List.of(tempPhase);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getLeagueTitles(candidates, phases);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.getDegradationTitle(phaseId));
    }

    @Test
    void getLeagueTitles_noChangeCandidate_titleAssigned() {
        // Arrange
        int phaseId = 3;
        var candidate = SeasonTestFactory.createSeasonGroupPlayerWithPositionAndPhaseId(UUID.randomUUID(), 1L, phaseId, 7);
        var tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPromotions(TournamentUtils.LEAGUE_ID, phaseId, 5, 10);
        List<SeasonGroupPlayer> candidates = List.of(candidate);
        List<TempTournamentPhase> phases = List.of(tempPhase);

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getLeagueTitles(candidates, phases);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().chessTitle()).isEqualTo(ChessTitlesUtil.getNoChangeTitle(phaseId));
    }

    @Test
    void getLeagueTitles_phaseNotFound_noTitleAssigned() {
        // Arrange
        var candidate = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        List<SeasonGroupPlayer> candidates = List.of(candidate);
        List<TempTournamentPhase> phases = List.of(); // No matching phase

        // Act
        List<GameSaveChessTitle> result = ChessTitlesUtil.getLeagueTitles(candidates, phases);

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    void getDegradationTitle_validPhaseId_returnsCorrectTitle() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getDegradationTitle(1)).isEqualTo(ChessTitlesUtil.DIVISION_1_PLAYER);
        assertThat(ChessTitlesUtil.getDegradationTitle(2)).isEqualTo(ChessTitlesUtil.DIVISION_2_PLAYER);
        assertThat(ChessTitlesUtil.getDegradationTitle(3)).isEqualTo(ChessTitlesUtil.DIVISION_3_PLAYER);
        assertThat(ChessTitlesUtil.getDegradationTitle(4)).isEqualTo(ChessTitlesUtil.DIVISION_4_PLAYER);
        assertThat(ChessTitlesUtil.getDegradationTitle(5)).isEqualTo(ChessTitlesUtil.DIVISION_5_PLAYER);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getDegradationTitle_invalidPhaseId_returnsNull() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getDegradationTitle(0)).isNull();
        assertThat(ChessTitlesUtil.getDegradationTitle(6)).isNull();
        assertThat(ChessTitlesUtil.getDegradationTitle(null)).isNull();
        assertThat(ChessTitlesUtil.getDegradationTitle(99)).isNull();
    }

    @Test
    void getNoChangeTitle_validPhaseId_returnsCorrectTitle() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getNoChangeTitle(1)).isEqualTo(ChessTitlesUtil.MASTER_DIVISION_PLAYER);
        assertThat(ChessTitlesUtil.getNoChangeTitle(2)).isEqualTo(ChessTitlesUtil.DIVISION_1_PLAYER);
        assertThat(ChessTitlesUtil.getNoChangeTitle(3)).isEqualTo(ChessTitlesUtil.DIVISION_2_PLAYER);
        assertThat(ChessTitlesUtil.getNoChangeTitle(4)).isEqualTo(ChessTitlesUtil.DIVISION_3_PLAYER);
        assertThat(ChessTitlesUtil.getNoChangeTitle(5)).isEqualTo(ChessTitlesUtil.DIVISION_4_PLAYER);
        assertThat(ChessTitlesUtil.getNoChangeTitle(6)).isEqualTo(ChessTitlesUtil.DIVISION_5_PLAYER);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getNoChangeTitle_invalidPhaseId_returnsNull() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getNoChangeTitle(0)).isNull();
        assertThat(ChessTitlesUtil.getNoChangeTitle(7)).isNull();
        assertThat(ChessTitlesUtil.getNoChangeTitle(null)).isNull();
        assertThat(ChessTitlesUtil.getNoChangeTitle(99)).isNull();
    }

    @Test
    void getPromotedTitle_validPhaseId_returnsCorrectTitle() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getPromotedTitle(1)).isEqualTo(ChessTitlesUtil.MASTER_DIVISION_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(2)).isEqualTo(ChessTitlesUtil.MASTER_DIVISION_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(3)).isEqualTo(ChessTitlesUtil.DIVISION_1_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(4)).isEqualTo(ChessTitlesUtil.DIVISION_2_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(5)).isEqualTo(ChessTitlesUtil.DIVISION_3_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(6)).isEqualTo(ChessTitlesUtil.DIVISION_4_PLAYER);
        assertThat(ChessTitlesUtil.getPromotedTitle(7)).isEqualTo(ChessTitlesUtil.DIVISION_5_PLAYER);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getPromotedTitle_invalidPhaseId_returnsNull() {
        // Arrange & Act & Assert
        assertThat(ChessTitlesUtil.getPromotedTitle(0)).isNull();
        assertThat(ChessTitlesUtil.getPromotedTitle(8)).isNull();
        assertThat(ChessTitlesUtil.getPromotedTitle(null)).isNull();
        assertThat(ChessTitlesUtil.getPromotedTitle(99)).isNull();
    }

}
