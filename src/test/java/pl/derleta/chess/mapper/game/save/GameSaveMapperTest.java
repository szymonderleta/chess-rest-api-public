package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.response.game.save.GameSaveResponse;
import pl.derleta.chess.factory.GameSaveStepTestFactory;
import pl.derleta.chess.repository.reference.StatusRepository;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class GameSaveMapperTest {

    @Autowired
    private GameSaveMapper mapper;

    @Autowired
    private StatusRepository statusRepository;


    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        StatusEntity statusEntity = statusRepository.findAll().getFirst();
        GameSaveStepEntity gameSaveStepEntity = GameSaveStepTestFactory.createEntity();
        GameSaveEntity entity = new GameSaveEntity();
        entity.setId(UUID.randomUUID());
        entity.setName("Test Save");
        entity.setPlayerId(1L);
        entity.setStatus(statusEntity);
        entity.setCurrentGameDate(java.sql.Date.valueOf("2021-01-01"));
        entity.setCurrentGameYear(2025);
        entity.setCurrentGameMonth(5);
        entity.setGameSaveStep(gameSaveStepEntity);
        entity.setAchievementProgress(0.20f);
        entity.setCreatedAt(java.sql.Timestamp.valueOf("2021-01-01 00:00:00"));
        entity.setUpdatedAt(java.sql.Timestamp.valueOf("2022-01-01 00:00:00"));

        // Act
        GameSave result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(gameSave -> {
                    assertThat(gameSave.id()).isEqualTo(entity.getId());
                    assertThat(gameSave.name()).isEqualTo("Test Save");
                    assertThat(gameSave.gameSavePlayerId()).isEqualTo(entity.getGameSavePlayerId());
                    assertThat(gameSave.playerId()).isEqualTo(1L);
                    assertThat(gameSave.status())
                            .isNotNull()
                            .satisfies(status -> {
                                assertThat(status.id()).isEqualTo(statusEntity.getId());
                                assertThat(status.name()).isEqualTo(statusEntity.getName());
                            });
                    assertThat(gameSave.currentGameDate()).isEqualTo(java.sql.Date.valueOf("2021-01-01"));
                    assertThat(gameSave.currentGameYear()).isEqualTo(2025);
                    assertThat(gameSave.currentGameMonth()).isEqualTo(5);
                    assertThat(gameSave.gameSaveStep())
                            .isNotNull()
                            .satisfies(gameSaveStep -> {
                                assertThat(gameSaveStep.id()).isEqualTo(gameSaveStepEntity.getId());
                                assertThat(gameSaveStep.nextStep()).isNotNull();
                                assertThat(gameSaveStep.nextStep().id()).isEqualTo(gameSaveStepEntity.getNextStep().getId());
                                assertThat(gameSaveStep.gameSaveId()).isEqualTo(gameSaveStepEntity.getGameSaveId());
                                assertThat(gameSaveStep.tournamentId()).isEqualTo(gameSaveStepEntity.getTournamentId());
                                assertThat(gameSaveStep.phaseId()).isEqualTo(gameSaveStepEntity.getPhaseId());
                                assertThat(gameSaveStep.round()).isEqualTo(gameSaveStepEntity.getRound());
                                assertThat(gameSaveStep.order()).isEqualTo(gameSaveStepEntity.getOrder());
                                assertThat(gameSaveStep.priority()).isEqualTo(gameSaveStepEntity.getPriority());
                            });
                    assertThat(gameSave.achievementProgress()).isEqualTo(0.20f);
                    assertThat(gameSave.createdAt()).isEqualTo(java.sql.Timestamp.valueOf("2021-01-01 00:00:00"));
                    assertThat(gameSave.updatedAt()).isEqualTo(java.sql.Timestamp.valueOf("2022-01-01 00:00:00"));
                });
    }

    @Test
    void toResponse_validEntity_returnsResponseObject() {
        // Arrange
        Status statusModel = new Status(1, "Active", "The game is currently active.");
        GameSaveStep gameSaveStepModel = GameSaveStepTestFactory.createModel();
        GameSave model = new GameSave(
                UUID.randomUUID(),
                "Test Save",
                UUID.randomUUID(),
                1L,
                statusModel,
                java.sql.Date.valueOf("2021-01-01"),
                2025,
                5,
                gameSaveStepModel,
                0.20f,
                java.sql.Timestamp.valueOf("2021-01-01 00:00:00"),
                java.sql.Timestamp.valueOf("2022-01-01 00:00:00")
        );

        // Act
        GameSaveResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(model.id());
                    assertThat(response.getName()).isEqualTo(model.name());
                    assertThat(response.getGameSavePlayerId()).isEqualTo(model.gameSavePlayerId());
                    assertThat(response.getPlayerId()).isEqualTo(model.playerId());
                    assertThat(response.getStatus())
                            .isNotNull()
                            .satisfies(status -> {
                                assertThat(status.id()).isEqualTo(statusModel.id());
                                assertThat(status.name()).isEqualTo(statusModel.name());
                            });
                    assertThat(response.getCurrentGameDate()).isEqualTo(model.currentGameDate());
                    assertThat(response.getCurrentGameYear()).isEqualTo(2025);
                    assertThat(response.getCurrentGameMonth()).isEqualTo(5);
                    assertThat(response.getGameSaveStep())
                            .isNotNull()
                            .satisfies(gameSaveStep -> {
                                assertThat(gameSaveStep.id()).isEqualTo(gameSaveStepModel.id());
                                assertThat(gameSaveStep.nextStep()).isNotNull()
                                        .satisfies(nextStep -> {
                                            assertThat(nextStep.id()).isEqualTo(gameSaveStepModel.nextStep().id());
                                            assertThat(nextStep.name()).isEqualTo(gameSaveStepModel.nextStep().name());
                                        });
                                assertThat(gameSaveStep.gameSaveId()).isEqualTo(gameSaveStepModel.gameSaveId());
                                assertThat(gameSaveStep.tournamentId()).isEqualTo(gameSaveStepModel.tournamentId());
                                assertThat(gameSaveStep.phaseId()).isEqualTo(gameSaveStepModel.phaseId());
                                assertThat(gameSaveStep.round()).isEqualTo(gameSaveStepModel.round());
                                assertThat(gameSaveStep.order()).isEqualTo(gameSaveStepModel.order());
                                assertThat(gameSaveStep.priority()).isEqualTo(gameSaveStepModel.priority());
                                assertThat(gameSaveStep.date()).isEqualTo(gameSaveStepModel.date());
                            });
                    assertThat(response.getAchievementProgress()).isEqualTo(0.20f);
                    assertThat(response.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(response.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        Status statusModel = new Status(1, "Active", "The game is currently active.");
        GameSaveStep gameSaveStepModel = GameSaveStepTestFactory.createModel();
        GameSave model = new GameSave(
                UUID.randomUUID(),
                "Test Save",
                UUID.randomUUID(),
                1L,
                statusModel,
                java.sql.Date.valueOf("2021-01-01"),
                2025,
                5,
                gameSaveStepModel,
                0.20f,
                java.sql.Timestamp.valueOf("2021-01-01 00:00:00"),
                java.sql.Timestamp.valueOf("2022-01-01 00:00:00")
        );

        // Act
        GameSaveEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId()).isEqualTo(model.id());
                    assertThat(entity.getName()).isEqualTo(model.name());
                    assertThat(entity.getGameSavePlayerId()).isEqualTo(model.gameSavePlayerId());
                    assertThat(entity.getPlayerId()).isEqualTo(model.playerId());
                    assertThat(entity.getStatus()).isNotNull();
                    assertThat(entity.getStatus().getId()).isEqualTo(statusModel.id());
                    assertThat(entity.getStatus().getName()).isEqualTo(statusModel.name());
                    assertThat(entity.getCurrentGameDate()).isEqualTo(model.currentGameDate());
                    assertThat(entity.getCurrentGameYear()).isEqualTo(2025);
                    assertThat(entity.getCurrentGameMonth()).isEqualTo(5);

                    assertThat(entity.getGameSaveStep()).isNotNull();
                    assertThat(entity.getGameSaveStep().getId()).isEqualTo(gameSaveStepModel.id());
                    assertThat(entity.getGameSaveStep().getNextStep()).isNotNull();
                    assertThat(entity.getGameSaveStep().getNextStep().getId()).isEqualTo(gameSaveStepModel.nextStep().id());
                    assertThat(entity.getGameSaveStep().getNextStep().getName()).isEqualTo(gameSaveStepModel.nextStep().name());
                    assertThat(entity.getGameSaveStep().getGameSaveId()).isEqualTo(gameSaveStepModel.gameSaveId());
                    assertThat(entity.getGameSaveStep().getTournamentId()).isEqualTo(gameSaveStepModel.tournamentId());
                    assertThat(entity.getGameSaveStep().getPhaseId()).isEqualTo(gameSaveStepModel.phaseId());
                    assertThat(entity.getGameSaveStep().getRound()).isEqualTo(gameSaveStepModel.round());
                    assertThat(entity.getGameSaveStep().getOrder()).isEqualTo(gameSaveStepModel.order());
                    assertThat(entity.getGameSaveStep().getPriority()).isEqualTo(gameSaveStepModel.priority());
                    assertThat(entity.getGameSaveStep().getDate()).isEqualTo(gameSaveStepModel.date());

                    assertThat(entity.getAchievementProgress()).isEqualTo(0.20f);
                    assertThat(entity.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(entity.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

}
