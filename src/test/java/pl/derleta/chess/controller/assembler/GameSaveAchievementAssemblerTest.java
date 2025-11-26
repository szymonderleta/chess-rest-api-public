package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveAchievementController;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.factory.AchievementTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveAchievementAssemblerTest {

    @Mock
    private GameSaveAchievementMapper mapper;

    @InjectMocks
    private GameSaveAchievementAssembler assembler;


    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        GameSaveAchievement domainObject = AchievementTestFactory.createGameSaveAchievement();
        GameSaveAchievementResponse response = AchievementTestFactory.createGameSaveAchievementResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveAchievementController.class)
                .withRel("gameSaveAchievements");

        // Act
        GameSaveAchievementResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getLinks())
                .isNotEmpty()
                .hasSize(1)
                .contains(expectedLink);
        verify(mapper).toResponse(domainObject);
    }

    @Test
    void toModel_validDomainObject_preservesResponseData() {
        // Arrange
        GameSaveAchievement domainObject = AchievementTestFactory.createGameSaveAchievement();
        GameSaveAchievementResponse response = AchievementTestFactory.createGameSaveAchievementResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveAchievementResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getScore()).isEqualTo(domainObject.score());
        assertThat(result.getLevel()).isEqualTo(domainObject.level());
        assertThat(result.getToNextLevel()).isEqualTo(domainObject.toNextLevel());
        assertThat(result.getCreatedAt()).isEqualTo(domainObject.createdAt());
        assertThat(result.getUpdatedAt()).isEqualTo(domainObject.updatedAt());
        verify(mapper).toResponse(domainObject);
    }

}
