package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.factory.GameSaveStepTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class GameSaveStepMapperTest {

    @Autowired
    private GameSaveStepMapper mapper;

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveStepEntity entity = GameSaveStepTestFactory.createEntity();

        // Act
        GameSaveStep result = mapper.toModel(entity);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(entity.getId());
        assertThat(result.nextStep()).isNotNull()
                .satisfies(nextStep -> {
                    assertThat(nextStep.id()).isEqualTo(entity.getNextStep().getId());
                    assertThat(nextStep.name()).isEqualTo(entity.getNextStep().getName());
                });
        assertThat(result.gameSaveId()).isEqualTo(entity.getGameSaveId());
        assertThat(result.tournamentId()).isEqualTo(entity.getTournamentId());
        assertThat(result.phaseId()).isEqualTo(entity.getPhaseId());
        assertThat(result.round()).isEqualTo(entity.getRound());
        assertThat(result.priority()).isEqualTo(entity.getPriority());
        assertThat(result.order()).isEqualTo(entity.getOrder());
        assertThat(result.date()).isEqualTo(entity.getDate());
        assertThat(result.completed()).isEqualTo(entity.getCompleted());
        assertThat(result.createdAt()).isEqualTo(entity.getCreatedAt());
        assertThat(result.updatedAt()).isEqualTo(entity.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveStep model = GameSaveStepTestFactory.createModel();

        // Act
        GameSaveStepEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(model.id());
        assertThat(result.getNextStep()).isNotNull();
        assertThat(result.getNextStep().getId()).isEqualTo(model.nextStep().id());
        assertThat(result.getNextStep().getName()).isEqualTo(model.nextStep().name());
        assertThat(result.getGameSaveId()).isEqualTo(model.gameSaveId());
        assertThat(result.getTournamentId()).isEqualTo(model.tournamentId());
        assertThat(result.getPhaseId()).isEqualTo(model.phaseId());
        assertThat(result.getRound()).isEqualTo(model.round());
        assertThat(result.getPriority()).isEqualTo(model.priority());
        assertThat(result.getOrder()).isEqualTo(model.order());
        assertThat(result.getDate()).isEqualTo(model.date());
        assertThat(result.getCompleted()).isEqualTo(model.completed());
        assertThat(result.getCreatedAt()).isEqualTo(model.createdAt());
        assertThat(result.getUpdatedAt()).isEqualTo(model.updatedAt());
    }

}
