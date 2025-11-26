package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveRankingSeasonController;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingSeasonResponse;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveRankingSeasonAssemblerTest {

    @Mock
    private GameSaveRankingSeasonMapper mapper;

    @InjectMocks
    private GameSaveRankingSeasonAssembler assembler;

    private GameSaveRankingSeasonResponse createGameSaveRankingSeasonResponse(GameSaveRankingSeason domainObject) {
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayer(true, null);

        return GameSaveRankingSeasonResponse.builder()
                .id(domainObject.id())
                .gameSaveId(domainObject.gameSaveId())
                .gameSavePlayer(gameSavePlayer)
                .position(domainObject.position())
                .points(domainObject.points())
                .winRatio(domainObject.winRatio())
                .wins(domainObject.wins())
                .draws(domainObject.draws())
                .loses(domainObject.loses())
                .createdAt(domainObject.createdAt())
                .updatedAt(domainObject.updatedAt())
                .build();
    }

    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        GameSaveRankingSeason domainObject = RankingTestFactory.createGameSaveRankingSeason();
        GameSaveRankingSeasonResponse response = createGameSaveRankingSeasonResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveRankingSeasonController.class)
                .withRel("gameSaveRankingSeason");

        // Act
        GameSaveRankingSeasonResponse result = assembler.toModel(domainObject);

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
        GameSaveRankingSeason domainObject = RankingTestFactory.createGameSaveRankingSeason();
        GameSaveRankingSeasonResponse response = GameSaveRankingSeasonResponse.builder()
                .id(domainObject.id())
                .gameSaveId(domainObject.gameSaveId())
                .gameSavePlayer(domainObject.gameSavePlayer())
                .position(domainObject.position())
                .points(domainObject.points())
                .winRatio(domainObject.winRatio())
                .wins(domainObject.wins())
                .draws(domainObject.draws())
                .loses(domainObject.loses())
                .createdAt(domainObject.createdAt())
                .updatedAt(domainObject.updatedAt())
                .build();

        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveRankingSeasonResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result)
                .usingRecursiveComparison()
                .isEqualTo(response);
        verify(mapper).toResponse(domainObject);
    }

}