package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.factory.GameSaveTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class AchievementCountersUtilsTest {

    @Test
    void updateMonthCounters_playerIsMvpAndInTop100WithEnoughPoints_allCountersUpdated() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 1, 250)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(56, gameSave.id(), 2.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievementCounter(86, gameSave.id(), 100.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievementCounter(87, gameSave.id(), 50.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievementCounter(88, gameSave.id(), 3.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievementCounter(89, gameSave.id(), 1.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertEquals(5, result.size());
        assertEquals(3.0, Objects.requireNonNull(result.stream().filter(c -> c.achievementId() == 56).findFirst().orElse(null)).value());
        assertEquals(250.0, Objects.requireNonNull(result.stream().filter(c -> c.achievementId() == 86).findFirst().orElse(null)).value());
        assertEquals(150.0, Objects.requireNonNull(result.stream().filter(c -> c.achievementId() == 87).findFirst().orElse(null)).value());
        assertEquals(4.0, Objects.requireNonNull(result.stream().filter(c -> c.achievementId() == 88).findFirst().orElse(null)).value());
        assertEquals(2.0, Objects.requireNonNull(result.stream().filter(c -> c.achievementId() == 89).findFirst().orElse(null)).value());
    }

    @Test
    void updateMonthCounters_playerNotMvpButInRanking_onlyRankingCountersUpdated() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        Long mvpPlayerId = playerId + 1;

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(mvpPlayerId, 1, 1, 200),
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 50, 120)
        );

        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertEquals(4, result.size());
        assertFalse(result.stream().anyMatch(c -> c.achievementId() == 56));
        assertTrue(result.stream().anyMatch(c -> c.achievementId() == 86));
        assertTrue(result.stream().anyMatch(c -> c.achievementId() == 87));
        assertTrue(result.stream().anyMatch(c -> c.achievementId() == 88));
        assertTrue(result.stream().anyMatch(c -> c.achievementId() == 89));
    }

    @Test
    void updateMonthCounters_playerBelowTop100_top100CounterResetToZero() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 150, 100)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(88, gameSave.id(), 5.0, new Timestamp(0), new Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        GameSaveAchievementCounter top100Counter = result.stream()
                .filter(c -> c.achievementId() == 88)
                .findFirst()
                .orElse(null);
        assertNotNull(top100Counter);
        assertEquals(0.0, top100Counter.value());
    }

    @Test
    void updateMonthCounters_monthlyPointsBelowThreshold_consecutiveMonthsCounterResetToZero() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 50, 50)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(86, gameSave.id(), 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievementCounter(89, gameSave.id(), 3.0, new Timestamp(0), new Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        GameSaveAchievementCounter consecutiveCounter = result.stream()
                .filter(c -> c.achievementId() == 89)
                .findFirst()
                .orElse(null);
        assertNotNull(consecutiveCounter);
        assertEquals(0.0, consecutiveCounter.value());
    }

    @Test
    void updateMonthCounters_monthlyPointsAboveThreshold_consecutiveMonthsCounterIncremented() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 50, 250)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(86, gameSave.id(), 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievementCounter(89, gameSave.id(), 2.0, new Timestamp(0), new Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        GameSaveAchievementCounter consecutiveCounter = result.stream()
                .filter(c -> c.achievementId() == 89)
                .findFirst()
                .orElse(null);
        assertNotNull(consecutiveCounter);
        assertEquals(3.0, consecutiveCounter.value());
    }

    @Test
    void updateMonthCounters_playerNotInRanking_onlyMvpCounterIfApplicable() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        Long otherPlayerId = playerId + 1;

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(otherPlayerId, 1, 1, 200)
        );

        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void updateMonthCounters_emptySeasonRanking_returnsEmptyList() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        List<GameSaveRankingSeason> seasonRanking = List.of();
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void updateMonthCounters_noExistingCounters_newCountersCreated() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 1, 150)
        );

        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertEquals(5, result.size());
        result.forEach(counter -> {
            assertNotNull(counter.gameSaveId());
            assertNotNull(counter.createdAt());
            assertNotNull(counter.updatedAt());
        });
    }

    @Test
    void updateMonthCounters_exactlyTop100Position_top100CounterIncremented() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 100, 120)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(88, gameSave.id(), 4.0, new Timestamp(0), new Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        GameSaveAchievementCounter top100Counter = result.stream()
                .filter(c -> c.achievementId() == 88)
                .findFirst()
                .orElse(null);
        assertNotNull(top100Counter);
        assertEquals(5.0, top100Counter.value());
    }

    @Test
    void updateMonthCounters_exactlyThresholdPoints_consecutiveMonthsCounterIncremented() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();

        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 50, 100)
        );

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(86, gameSave.id(), 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievementCounter(89, gameSave.id(), 1.0, new Timestamp(0), new Timestamp(0))
        );

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        GameSaveAchievementCounter consecutiveCounter = result.stream()
                .filter(c -> c.achievementId() == 89)
                .findFirst()
                .orElse(null);
        assertNotNull(consecutiveCounter);
        assertEquals(2.0, consecutiveCounter.value());
    }

    @Test
    void updateMVPCounter_mvpSamePlayer_existingCounter_incremented() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 1)
        );
        UUID existingCounterGameSaveId = UUID.randomUUID();
        Timestamp createdAt = Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"));
        List<GameSaveAchievementCounter> counters = new ArrayList<>(List.of(
                new GameSaveAchievementCounter(
                        AchievementCountersUtils.SEASON_MVP_COUNTER_ACHIEVEMENT_ID,
                        existingCounterGameSaveId,
                        3.0,
                        createdAt,
                        createdAt
                )
        ));

        // Act
        GameSaveAchievementCounter updated = AchievementCountersUtils.updateMVPCounter(counters, gameSave, seasonRanking);

        // Assert
        assertNotNull(updated, "Counter should be updated for MVP same player");
        assertEquals(AchievementCountersUtils.SEASON_MVP_COUNTER_ACHIEVEMENT_ID, updated.achievementId());
        assertEquals(4.0, updated.value());
        // existing counter gameSaveId should be preserved (not replaced with input gameSave)
        assertEquals(existingCounterGameSaveId, updated.gameSaveId());
        assertEquals(createdAt, updated.createdAt());
        assertTrue(updated.updatedAt().getTime() >= createdAt.getTime());
    }

    @Test
    void updateMVPCounter_mvpSamePlayer_noExistingCounter_createdWithValue1() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 1)
        );
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        GameSaveAchievementCounter created = AchievementCountersUtils.updateMVPCounter(counters, gameSave, seasonRanking);

        // Assert
        assertNotNull(created, "Counter should be created for MVP same player");
        assertEquals(AchievementCountersUtils.SEASON_MVP_COUNTER_ACHIEVEMENT_ID, created.achievementId());
        assertEquals(1.0, created.value());
        // when creating a new counter, gameSaveId should be taken from the current game save
        assertEquals(gameSave.id(), created.gameSaveId());
        assertNotNull(created.createdAt());
        assertNotNull(created.updatedAt());
        assertTrue(created.updatedAt().getTime() >= created.createdAt().getTime());
    }

    @Test
    void updateMVPCounter_mvpDifferentPlayer_returnsNull() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long differentPlayerId = gameSave.playerId() + 9999; // ensure different
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(differentPlayerId, 1, 1)
        );
        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(
                        AchievementCountersUtils.SEASON_MVP_COUNTER_ACHIEVEMENT_ID,
                        UUID.randomUUID(),
                        2.0,
                        Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                        Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
                )
        );

        // Act
        GameSaveAchievementCounter result = AchievementCountersUtils.updateMVPCounter(counters, gameSave, seasonRanking);

        // Assert
        assertNull(result, "Should return null when MVP is a different player");
    }

    @Test
    void updateMVPCounter_noMvpInRanking_returnsNull() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        // Provide rankings without position 1
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 2),
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 3)
        );
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        GameSaveAchievementCounter result = AchievementCountersUtils.updateMVPCounter(counters, gameSave, seasonRanking);

        // Assert
        assertNull(result, "Should return null when there is no MVP (position 1) in ranking");
    }

    @Test
    void updateMonthCounters_mvpSamePlayer_returnsListWithUpdatedCounter() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long playerId = gameSave.playerId();
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(playerId, 1, 1)
        );
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.size());
        assertEquals(1.0, result.getFirst().value());
        assertEquals(AchievementCountersUtils.SEASON_MVP_COUNTER_ACHIEVEMENT_ID, result.getFirst().achievementId());
    }

    @Test
    void updateMonthCounters_noMvp_returnsEmptyList() {
        // Arrange
        GameSave gameSave = GameSaveTestFactory.create();
        Long differentPlayerId = gameSave.playerId() + 5;
        List<GameSaveRankingSeason> seasonRanking = List.of(
                RankingTestFactory.createGameSaveRankingSeason(differentPlayerId, 1, 1)
        );
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.updateMonthCounters(counters, gameSave, seasonRanking);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should be empty when no MVP for given game save");
    }


    @Test
    void getValidResetEventCounters_emptyList_emptyListReturned() {
        // Arrange
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.getValidResetEventCounters(counters);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getValidResetEventCounters_mixedCounters_onlyValidAreReturned() {
        // Arrange
        Integer validId = AchievementCountersUtils.RESET_EVENT_COUNTERS_IDS.getFirst(); // pick known reset id (e.g. 2)
        UUID gs1 = UUID.randomUUID();
        UUID gs2 = UUID.randomUUID();
        List<GameSaveAchievementCounter> counters = getGameSaveAchievementCounters(validId, gs1, gs2);

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.getValidResetEventCounters(counters);

        // Assert
        assertEquals(1, result.size());
        GameSaveAchievementCounter r = result.getFirst();
        assertEquals(validId.intValue(), r.achievementId());
        assertEquals(5.0, r.value());
        assertEquals(gs1, r.gameSaveId());
    }

    private static List<GameSaveAchievementCounter> getGameSaveAchievementCounters(Integer validId, UUID gs1, UUID gs2) {
        GameSaveAchievementCounter included = new GameSaveAchievementCounter(validId, gs1, 5.0, Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")), Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        GameSaveAchievementCounter zeroValue = new GameSaveAchievementCounter(validId, gs2, 0.0, Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")), Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        GameSaveAchievementCounter notResetId = new GameSaveAchievementCounter(9999, gs1, 10.0, Timestamp.from(Instant.parse("2023-01-03T00:00:00Z")), Timestamp.from(Instant.parse("2023-01-03T00:00:00Z")));

        return List.of(included, zeroValue, notResetId);
    }

    @Test
    void resetEventCounters_emptyList_emptyListReturned() {
        // Arrange
        List<GameSaveAchievementCounter> counters = List.of();

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.resetEventCounters(counters);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void resetEventCounters_validCounters_valuesResetAndTimestampsPreserved() {
        // Arrange
        Integer validIdA = AchievementCountersUtils.RESET_EVENT_COUNTERS_IDS.get(0);
        Integer validIdB = AchievementCountersUtils.RESET_EVENT_COUNTERS_IDS.get(1);
        UUID gsA = UUID.randomUUID();
        UUID gsB = UUID.randomUUID();
        UUID gsIgnored = UUID.randomUUID(); // Different UUID for ignored counter
        Timestamp createdA = Timestamp.from(Instant.parse("2022-12-01T00:00:00Z"));
        Timestamp createdB = Timestamp.from(Instant.parse("2022-12-02T00:00:00Z"));
        Timestamp createdIgnored = Timestamp.from(Instant.parse("2022-12-03T00:00:00Z"));

        GameSaveAchievementCounter cA = new GameSaveAchievementCounter(validIdA, gsA, 7.0, createdA, createdA);
        GameSaveAchievementCounter cB = new GameSaveAchievementCounter(validIdB, gsB, 1.0, createdB, createdB);
        GameSaveAchievementCounter ignoredZero = new GameSaveAchievementCounter(validIdA, gsIgnored, 0.0, createdIgnored, createdIgnored);
        GameSaveAchievementCounter notResetId = new GameSaveAchievementCounter(12345, gsA, 9.0, createdA, createdA);

        List<GameSaveAchievementCounter> counters = List.of(cA, cB, ignoredZero, notResetId);

        // Act
        List<GameSaveAchievementCounter> result = AchievementCountersUtils.resetEventCounters(counters);

        // Assert
        // Only cA and cB should be reset
        assertEquals(2, result.size());

        for (GameSaveAchievementCounter updated : result) {
            // value should be reset to 0.0
            assertEquals(0.0, updated.value(), "Value should be reset to 0.0");

            // achievement id preserved
            assertTrue(List.of(validIdA, validIdB).contains(updated.achievementId()));

            // gameSaveId preserved from original counter
            if (Objects.equals(updated.achievementId(), validIdA)) {
                assertEquals(gsA, updated.gameSaveId());
                assertEquals(createdA, updated.createdAt());
                assertTrue(updated.updatedAt().getTime() >= createdA.getTime());
            } else {
                assertEquals(gsB, updated.gameSaveId());
                assertEquals(createdB, updated.createdAt());
                assertTrue(updated.updatedAt().getTime() >= createdB.getTime());
            }
        }

        // Ensure counters that had value 0 or non-reset ids are not present in a result
        assertFalse(result.stream().anyMatch(c -> Objects.equals(c.achievementId(), notResetId.achievementId())));
        // ignoredZero should not be in the result (different gameSaveId)
        assertFalse(result.stream().anyMatch(c -> c.gameSaveId().equals(gsIgnored)));
    }

}
