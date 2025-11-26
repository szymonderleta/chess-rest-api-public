package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class GameSaveRankingHistoryRepositoryTest {

    @Autowired
    private GameSaveRankingHistoryRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final Long playerId = 1001L;
    private final Date lastTenYearsDate = Date.valueOf(LocalDate.of(2014, 1, 1));
    private final Date lastYearDate = Date.valueOf(LocalDate.of(2023, 6, 1));
    private final Date firstDateEntry = Date.valueOf(LocalDate.of(2024, 6, 1));

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_whenDateIsLastYear_returns12Entries() {
        // arrange

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, playerId, lastYearDate);

        // assert
        assertThat(results).hasSize(12);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_whenDateIsLastTenYears_returns32EntriesAndFirstIsLatest() {
        // arrange

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, playerId, lastTenYearsDate);

        // assert
        assertThat(results).hasSize(32);
        assertThat(results.getFirst().getDate()).isEqualTo(firstDateEntry);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_whenNoResults_returnsEmptyList() {
        // arrange
        Date futureDate = Date.valueOf(LocalDate.of(2030, 1, 1));

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, playerId, futureDate);

        // assert
        assertThat(results).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_whenWrongPlayerId_returnsEmptyList() {
        // arrange
        Long wrongPlayerId = 9999L;

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, wrongPlayerId, lastTenYearsDate);

        // assert
        assertThat(results).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_whenWrongGameSaveId_returnsEmptyList() {
        // arrange
        UUID wrongGameSaveId = UUID.randomUUID();

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                wrongGameSaveId, playerId, lastTenYearsDate);

        // assert
        assertThat(results).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateGreaterThan_resultsAreSortedByDateDescending() {
        // arrange

        // act
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, playerId, lastTenYearsDate);

        // assert
        for (int i = 1; i < results.size(); i++) {
            assertThat(results.get(i - 1).getDate()).isAfterOrEqualTo(results.get(i).getDate());
        }
    }
}
