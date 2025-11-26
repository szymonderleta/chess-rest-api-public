package pl.derleta.chess.step.process.season.create;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.reference.tournament.TournamentGroup;
import pl.derleta.chess.domain.model.reference.tournament.TournamentType;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.reference.TournamentProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonTournamentProcessUpdater;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


class CreateSeasonTournamentProcessorTest {

    private final RawSeasonTournamentProcessUpdater updater = mock(RawSeasonTournamentProcessUpdater.class);
    private final CreateSeasonTournamentProcessor processor = new CreateSeasonTournamentProcessor(updater);

    private GameSaveSeason buildSeason(int year) {
        UUID gsId = UUID.randomUUID();
        GameSave gameSave = new GameSave(
                gsId, "gs", gsId, 1L,
                StatusFactory.IN_PROGRESS,
                new Date(System.currentTimeMillis()), year, 1,
                null, 0.0f,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())
        );
        return new GameSaveSeason(UUID.randomUUID(), gameSave, "Season", StatusFactory.IN_PROGRESS, year,
                new Ranking(year, "R"), new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()));
    }

    private Tournament tournament(int id, String name, int intervalYears, int firstSeason) {
        return new Tournament(id, name, "desc", new TournamentType(1, "type"), new TournamentGroup(1, "group"), intervalYears, firstSeason);
    }

    @Test
    void processList_interval1_includesAll() {
        // Arrange
        GameSaveSeason season = buildSeason(2026);
        Tournament t1 = tournament(1, "League", 1, 2000);
        Tournament t2 = tournament(2, "Cup", 1, 2020);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, List.of(t1, t2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act
        List<SeasonTournamentRaw> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.get(0).name().contains("League"));
        assertTrue(result.get(1).name().contains("Cup"));
        // Note: buildRaw assigns ids in current impl: gameSaveId <- season.id, seasonId <- gameSave.gameSave().id
        assertEquals(season.id(), result.get(0).gameSaveId());
        assertEquals(season.gameSave().id(), result.get(0).seasonId());
    }

    @Test
    void processList_interval2_matchingYear_includes() {
        // Arrange
        GameSaveSeason season = buildSeason(2026); // matches (2026-2020)%2==0
        Tournament t = tournament(3, "Biennial", 2, 2020);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, List.of(t)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act
        List<SeasonTournamentRaw> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.getFirst().name().contains("Biennial"));
    }

    @Test
    void processList_interval2_nonMatchingYear_excludes() {
        // Arrange
        GameSaveSeason season = buildSeason(2025); // (2025-2020)%2==1 -> exclude
        Tournament t = tournament(4, "Biennial", 2, 2020);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, List.of(t)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act
        List<SeasonTournamentRaw> result = processor.processList(dataMap, resultMap);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void processList_nullTournament_throwsNullPointerException() {
        // Arrange
        GameSaveSeason season = buildSeason(2026);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, Collections.singletonList((Tournament) null)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, season
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreateGameSeasonProcessor.class, buildSeason(2026)
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingSeasonResult_throwsIllegalArgumentException() {
        // Arrange
        Tournament t = tournament(5, "X", 1, 2000);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TournamentProcessProvider.class, List.of(t)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
