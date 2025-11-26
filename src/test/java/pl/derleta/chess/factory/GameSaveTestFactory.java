package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.util.factory.GameSaveFactory;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.util.factory.GameSaveFactory.STARTING_DATE;
import static pl.derleta.chess.util.factory.GameSaveFactory.getFirstGameSaveStatus;

public class GameSaveTestFactory {

    public static GameSaveEntity createGameSaveEntity() {
        UUID id = UUID.randomUUID();
        GameSaveStepEntity gameSaveStepEntity = GameSaveTestFactory.getFirstGameSaveStatusEntity(id);

        GameSaveEntity entity = new GameSaveEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Test Game Save");
        entity.setGameSavePlayerId(UUID.randomUUID());
        entity.setPlayerId(1L);
        entity.setStatus(StatusTestFactory.createStatusEntityInProgress());
        entity.setCurrentGameDate(Date.valueOf("2023-01-01"));
        entity.setCurrentGameYear(2023);
        entity.setCurrentGameMonth(1);
        entity.setGameSaveStep(gameSaveStepEntity);
        entity.setAchievementProgress(0.20f);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    private static GameSaveStepEntity getFirstGameSaveStatusEntity(UUID id) {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        NextStepEntity nextStepEntity = StepType.CREATE_SEASON.toNextStepEntity();
        GameSaveStepEntity entity = new GameSaveStepEntity();
        entity.setId(id);
        entity.setNextStep(nextStepEntity);
        entity.setGameSaveId(id);
        entity.setSeasonId(id);
        entity.setTournamentId(id);
        entity.setPhaseId(id);
        entity.setRound(1);
        entity.setOrder(1);
        entity.setPriority(100);
        entity.setDate(Date.valueOf("2023-01-01"));
        entity.setCompleted(false);
        entity.setCreatedAt(timestamp);
        entity.setUpdatedAt(timestamp);
        return entity;
    }

    public static GameSave createGameSave() {
        UUID id = UUID.randomUUID();
        return new GameSave(
                id,
                "Test Game Save",
                UUID.randomUUID(),
                1L,
                StatusTestFactory.createStatusInProgress(),
                Date.valueOf("2023-01-01"),
                2023,
                1,
                GameSaveFactory.getFirstGameSaveNextStep(id),
                0.20f,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveHistorySeason createGameSaveHistorySeason() {
        GameSaveRankingSeason rankingSeason = RankingTestFactory.createGameSaveRankingSeason();
        GameSaveAward gameSaveAward = AwardTestFactory.createGameSaveAward(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        GameSaveMedal gameSaveMedal = MedalTestFactory.createGameSaveMedal();

        return new GameSaveHistorySeason(
                rankingSeason,
                List.of(gameSaveAward),
                List.of(gameSaveMedal),
                null,
                null
        );
    }

    public static GameSave create() {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        UUID id = UUID.randomUUID();
        return new GameSave(
                id,
                "Test Factory Game Save",
                UUID.randomUUID(),
                123L,
                getFirstGameSaveStatus(),
                STARTING_DATE,
                STARTING_DATE.toLocalDate().getYear(),
                STARTING_DATE.toLocalDate().getMonthValue(),
                GameSaveFactory.getFirstGameSaveNextStep(id),
                0f,
                timestamp,
                timestamp
        );
    }

}
