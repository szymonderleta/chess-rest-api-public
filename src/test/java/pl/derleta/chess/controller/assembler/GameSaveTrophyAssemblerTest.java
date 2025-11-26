package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveTrophyController;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.domain.response.game.save.GameSaveTrophyResponse;
import pl.derleta.chess.factory.TrophyTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapperImpl;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveTrophyAssemblerTest {

    GameSaveSeasonMapper seasonMapper = new GameSaveSeasonMapperImpl();

    @Mock
    private GameSaveTrophyMapper mapper;

    @InjectMocks
    private GameSaveTrophyAssembler assembler;

    private GameSaveTrophyResponse createGameSaveTrophyResponse(GameSaveTrophy trophy) {
        GameSaveSeasonResponse seasonResponse = seasonMapper.toResponse(trophy.firstSeason());
        return GameSaveTrophyResponse.builder()
                .id(trophy.id())
                .gameSaveId(trophy.gameSaveId())
                .trophy(trophy.trophy())
                .bestPlace(trophy.bestPlace())
                .times(trophy.times())
                .firstSeason(seasonResponse)
                .createdAt(trophy.createdAt())
                .updatedAt(trophy.updatedAt())
                .build();
    }

    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        GameSaveTrophy domainObject = TrophyTestFactory.createGameSaveTrophy();
        GameSaveTrophyResponse response = createGameSaveTrophyResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveTrophyController.class)
                .withRel("gameSaveTrophies");

        // Act
        GameSaveTrophyResponse result = assembler.toModel(domainObject);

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
        GameSaveTrophy domainObject = TrophyTestFactory.createGameSaveTrophy();
        GameSaveTrophyResponse response = createGameSaveTrophyResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveTrophyResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getId()).isEqualTo(domainObject.id());
        assertThat(result.getGameSaveId()).isEqualTo(domainObject.gameSaveId());
        assertThat(result.getTrophy()).isEqualTo(domainObject.trophy());
        assertThat(result.getBestPlace()).isEqualTo(domainObject.bestPlace());
        assertThat(result.getTimes()).isEqualTo(domainObject.times());

        assertThat(result.getFirstSeason())
                .isNotNull()
                .satisfies(seasonResponse -> {
                    assertThat(seasonResponse.getId()).isEqualTo(domainObject.firstSeason().id());
                    assertThat(seasonResponse.getGameSave().id()).isEqualTo(domainObject.firstSeason().gameSave().id());
                    assertThat(seasonResponse.getName()).isEqualTo(domainObject.firstSeason().name());
                    assertThat(seasonResponse.getStatus()).isEqualTo(domainObject.firstSeason().status());
                    assertThat(seasonResponse.getYear()).isEqualTo(domainObject.firstSeason().year());
                    assertThat(seasonResponse.getRanking()).isEqualTo(domainObject.firstSeason().ranking());
                    assertThat(seasonResponse.getCreatedAt()).isEqualTo(domainObject.firstSeason().createdAt());
                    assertThat(seasonResponse.getUpdatedAt()).isEqualTo(domainObject.firstSeason().updatedAt());
                });

        assertThat(result.getCreatedAt()).isEqualTo(domainObject.createdAt());
        assertThat(result.getUpdatedAt()).isEqualTo(domainObject.updatedAt());
        verify(mapper).toResponse(domainObject);
    }

}