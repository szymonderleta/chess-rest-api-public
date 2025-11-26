package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public final class GameSaveStepTestFactory {

    private GameSaveStepTestFactory() {
    }

    public static GameSaveStepEntity createEntity() {
        NextStepEntity nextStepEntity = createNextStepEntity();
        GameSaveStepEntity entity = new GameSaveStepEntity();
        entity.setId(UUID.randomUUID());
        entity.setNextStep(nextStepEntity);
        entity.setGameSaveId(UUID.randomUUID());
        entity.setSeasonId(UUID.randomUUID());
        entity.setTournamentId(UUID.randomUUID());
        entity.setPhaseId(UUID.randomUUID());
        entity.setRound(1);
        entity.setOrder(1);
        entity.setPriority(100);
        entity.setDate(Date.valueOf("2023-01-01"));
        entity.setCompleted(false);
        entity.setCreatedAt(Timestamp.valueOf("2023-01-01 00:00:00"));
        entity.setCreatedAt(Timestamp.valueOf("2023-01-01 00:00:00"));
        return entity;
    }

    public static NextStepEntity createNextStepEntity() {
        NextStepEntity entity = new NextStepEntity();
        entity.setName("TEST_STEP");
        entity.setDescription("This is a test step for unit testing purposes.");
        entity.setId(1);
        return entity;
    }

    public static GameSaveStep createModel() {
        NextStep nextStep = createNextStep();
        return new GameSaveStep(
                UUID.randomUUID(),
                nextStep,
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                1,
                100,
                Date.valueOf("2023-01-01"),
                false,
                Timestamp.from(Instant.now()),
                Timestamp.from(Instant.now())
        );
    }

    public static NextStep createNextStep() {
        return new NextStep(1, "TEST_STEP", "Test description", 123);
    }

}
