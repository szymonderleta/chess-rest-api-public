package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveSeasonController;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveSeasonAssemblerTest {

    @Mock
    private GameSaveSeasonMapper mapper;

    @InjectMocks
    private GameSaveSeasonAssembler assembler;

    private GameSaveSeasonResponse createGameSaveSeasonResponse(GameSaveSeason domainObject) {
        return GameSaveSeasonResponse.builder()
                .id(domainObject.id())
                .gameSave(domainObject.gameSave())
                .name(domainObject.name())
                .status(domainObject.status())
                .year(domainObject.year())
                .ranking(domainObject.ranking())
                .createdAt(domainObject.createdAt())
                .updatedAt(domainObject.updatedAt())
                .build();
    }

    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        GameSaveSeason domainObject = SeasonTestFactory.createGameSaveSeason();
        GameSaveSeasonResponse response = createGameSaveSeasonResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveSeasonController.class)
                .withRel("gameSaveSeason");

        // Act
        GameSaveSeasonResponse result = assembler.toModel(domainObject);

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
        GameSaveSeason domainObject = SeasonTestFactory.createGameSaveSeason();
        GameSaveSeasonResponse response = createGameSaveSeasonResponse(domainObject);

        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveSeasonResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result)
                .usingRecursiveComparison()
                .isEqualTo(response);
        verify(mapper).toResponse(domainObject);
    }

}