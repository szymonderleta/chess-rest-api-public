package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveAwardController;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.response.game.save.GameSaveAwardResponse;
import pl.derleta.chess.factory.AwardTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveAwardAssemblerTest {

    @Mock
    private GameSaveAwardMapper mapper;

    @InjectMocks
    private GameSaveAwardAssembler assembler;

    private GameSaveAwardResponse createGameSaveAwardResponse(GameSaveAward award) {
        return GameSaveAwardResponse.builder()
                .id(award.id())
                .gameSaveId(award.gameSaveId())
                .seasonId(award.seasonId())
                .award(award.award())
                .bestPlayer(award.bestPlayer())
                .bestScore(award.bestScore())
                .playerScore(award.playerScore())
                .createdAt(award.createdAt())
                .updatedAt(award.updatedAt())
                .build();
    }

    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        GameSaveAward domainObject = AwardTestFactory.createGameSaveAward();
        GameSaveAwardResponse response = createGameSaveAwardResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveAwardController.class)
                .withRel("gameSaveAwards");

        // Act
        GameSaveAwardResponse result = assembler.toModel(domainObject);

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
        GameSaveAward domainObject = AwardTestFactory.createGameSaveAward();
        GameSaveAwardResponse response = createGameSaveAwardResponse(domainObject);
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        GameSaveAwardResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getId()).isEqualTo(domainObject.id());
        assertThat(result.getGameSaveId()).isEqualTo(domainObject.gameSaveId());
        assertThat(result.getSeasonId()).isEqualTo(domainObject.seasonId());
        assertThat(result.getAward()).isEqualTo(domainObject.award());
        assertThat(result.getBestPlayer()).isEqualTo(domainObject.bestPlayer());
        assertThat(result.getBestScore()).isEqualTo(domainObject.bestScore());
        assertThat(result.getPlayerScore()).isEqualTo(domainObject.playerScore());
        assertThat(result.getCreatedAt()).isEqualTo(domainObject.createdAt());
        assertThat(result.getUpdatedAt()).isEqualTo(domainObject.updatedAt());
        verify(mapper).toResponse(domainObject);
    }

}
