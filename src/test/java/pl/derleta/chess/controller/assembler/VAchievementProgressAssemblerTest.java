package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveAchievementController;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;
import pl.derleta.chess.factory.AchievementTestFactory;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class VAchievementProgressAssemblerTest {

    @Mock
    private VAchievementProgressMapper mapper;

    @InjectMocks
    private VAchievementProgressAssembler assembler;


    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        VAchievementProgress domainObject = AchievementTestFactory.createVAchievementProgress();
        VAchievementProgressResponse response = AchievementTestFactory.createVAchievementProgressResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveAchievementController.class)
                .slash("progress")
                .withRel("achievementProgress")
                .expand(Map.of("gameSaveId", response.getGameSaveId()));

        // Act
        VAchievementProgressResponse result = assembler.toModel(domainObject);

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
        VAchievementProgress domainObject = AchievementTestFactory.createVAchievementProgress();
        VAchievementProgressResponse response = AchievementTestFactory.createVAchievementProgressResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        VAchievementProgressResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getGameSaveId()).isEqualTo(domainObject.gameSaveId());
        assertThat(result.getTotalPoints()).isEqualTo(domainObject.totalPoints());
        assertThat(result.getTotalAchievements()).isEqualTo(domainObject.totalAchievements());
        assertThat(result.getCalculatedProgress()).isEqualTo(domainObject.calculatedProgress());
        verify(mapper).toResponse(domainObject);
    }

}