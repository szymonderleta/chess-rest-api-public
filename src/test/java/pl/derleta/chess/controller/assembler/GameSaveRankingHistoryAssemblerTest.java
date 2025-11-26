package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveRankingHistoryController;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveRankingHistoryAssemblerTest {

    @Mock
    private GameSaveRankingHistoryMapper mapper;

    @InjectMocks
    private GameSaveRankingHistoryAssembler assembler;

    private GameSaveRankingHistoryResponse createGameSaveRankingHistoryResponse(GameSaveRankingHistory domainObject) {
        return GameSaveRankingHistoryResponse.builder()
                .id(domainObject.id())
                .gameSaveId(domainObject.gameSaveId())
                .playerId(domainObject.playerId())
                .date(domainObject.date())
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
        GameSaveRankingHistory domainObject = RankingTestFactory.createGameSaveRankingHistory();
        GameSaveRankingHistoryResponse response = createGameSaveRankingHistoryResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveRankingHistoryController.class)
                .withRel("gameSaveRankingHistory");

        // Act
        GameSaveRankingHistoryResponse result = assembler.toModel(domainObject);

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
        GameSaveRankingHistory domainObject = RankingTestFactory.createGameSaveRankingHistory();
        GameSaveRankingHistoryResponse response = createGameSaveRankingHistoryResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveRankingHistoryResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getId()).isEqualTo(domainObject.id());
        assertThat(result.getGameSaveId()).isEqualTo(domainObject.gameSaveId());
        assertThat(result.getPlayerId()).isEqualTo(domainObject.playerId());
        assertThat(result.getDate()).isEqualTo(domainObject.date());
        assertThat(result.getPosition()).isEqualTo(domainObject.position());
        assertThat(result.getPoints()).isEqualTo(domainObject.points());
        assertThat(result.getWinRatio()).isEqualTo(domainObject.winRatio());
        assertThat(result.getWins()).isEqualTo(domainObject.wins());
        assertThat(result.getDraws()).isEqualTo(domainObject.draws());
        assertThat(result.getLoses()).isEqualTo(domainObject.loses());
        assertThat(result.getCreatedAt()).isEqualTo(domainObject.createdAt());
        assertThat(result.getUpdatedAt()).isEqualTo(domainObject.updatedAt());
        verify(mapper).toResponse(domainObject);
    }

}
