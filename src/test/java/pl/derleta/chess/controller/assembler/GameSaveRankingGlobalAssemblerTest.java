package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveRankingGlobalController;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingGlobalResponse;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveRankingGlobalAssemblerTest {

    @Mock
    private GameSaveRankingGlobalMapper mapper;

    @InjectMocks
    private GameSaveRankingGlobalAssembler assembler;

    private GameSaveRankingGlobalResponse createGameSaveRankingGlobalResponse(GameSaveRankingGlobal domainObject) {
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayer(true, null);

        return GameSaveRankingGlobalResponse.builder()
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
        GameSaveRankingGlobal domainObject = RankingTestFactory.createGameSaveRankingGlobal();
        GameSaveRankingGlobalResponse response = createGameSaveRankingGlobalResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveRankingGlobalController.class)
                .withRel("gameSaveRankingGlobal");

        // Act
        GameSaveRankingGlobalResponse result = assembler.toModel(domainObject);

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
        GameSaveRankingGlobal domainObject = RankingTestFactory.createGameSaveRankingGlobal();
        GameSaveRankingGlobalResponse response = GameSaveRankingGlobalResponse.builder()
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
        GameSaveRankingGlobalResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result)
                .usingRecursiveComparison()
                .isEqualTo(response);
        verify(mapper).toResponse(domainObject);
    }

}
