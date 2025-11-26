package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.factory.GameSaveTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveHistorySeasonMapperTest {

    private final GameSaveHistorySeasonMapper mapper = new GameSaveHistorySeasonMapperImpl();

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveHistorySeason model = GameSaveTestFactory.createGameSaveHistorySeason();

        // Act
        GameSaveHistorySeasonResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);

        assertThat(result.getRankingSeason())
                .isNotNull()
                .satisfies(ranking -> {
                    assertThat(ranking).isInstanceOf(GameSaveRankingSeason.class);
                    assertThat(ranking.id()).isEqualTo(model.rankingSeason().id());
                    assertThat(ranking.rankingId()).isEqualTo(model.rankingSeason().rankingId());
                    assertThat(ranking.wins()).isEqualTo(model.rankingSeason().wins());
                    assertThat(ranking.draws()).isEqualTo(model.rankingSeason().draws());
                    assertThat(ranking.loses()).isEqualTo(model.rankingSeason().loses());
                });

        assertThat(result.getAwards())
                .isNotNull()
//                .hasSize(1)
                .satisfies(awards -> {
                    GameSaveAward expectedAward = model.awards().getFirst();
                    GameSaveAward actualAward = awards.getFirst();
                    assertThat(actualAward.id()).isEqualTo(expectedAward.id());
                    assertThat(actualAward.gameSaveId()).isEqualTo(expectedAward.gameSaveId());
                    assertThat(actualAward.seasonId()).isEqualTo(expectedAward.seasonId());
                });

        assertThat(result.getMedals())
                .isNotNull()
                .satisfies(medals -> {
                    GameSaveMedal expectedMedal = model.medals().getFirst();
                    GameSaveMedal actualMedal = medals.getFirst();
                    assertThat(actualMedal.id()).isEqualTo(expectedMedal.id());
                    assertThat(actualMedal.gameSaveId()).isEqualTo(expectedMedal.gameSaveId());
                    assertThat(actualMedal.seasonId()).isEqualTo(expectedMedal.seasonId());
                });

        assertThat(result.getTotalGames()).isEqualTo(model.totalGames());
        assertThat(result.getTotalPrizes()).isEqualTo(model.totalPrizes());
    }

}