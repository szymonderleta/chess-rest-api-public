package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import pl.derleta.chess.controller.GameSaveHistoryController;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveHistorySeasonResponse;
import pl.derleta.chess.factory.AwardTestFactory;
import pl.derleta.chess.factory.MedalTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveHistorySeasonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveHistoryAssemblerTest {

    @Mock
    private GameSaveHistorySeasonMapper mapper;

    @InjectMocks
    private GameSaveHistoryAssembler assembler;

    @Test
    void toModel_validDomainObject_returnsResponseWithLinks() {
        // Arrange
        GameSaveHistorySeason domainObject = createGameSaveHistorySeason();
        GameSaveHistorySeasonResponse response = new GameSaveHistorySeasonResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        Link expectedLink = linkTo(GameSaveHistoryController.class)
                .withRel("gameSaveHistorySeason");

        // Act
        GameSaveHistorySeasonResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getLinks())
                .isNotEmpty()
                .hasSize(1)
                .contains(expectedLink);
        verify(mapper).toResponse(domainObject);
    }

    @Test
    void toPagedModel_validPage_returnsPagedModelWithNavigationLinks() {
        // Arrange
        GameSaveHistorySeason season = createGameSaveHistorySeason();
        Page<GameSaveHistorySeason> page = new PageImpl<>(
                List.of(season),
                PageRequest.of(1, 10),
                25
        );

        GameSaveHistorySeasonResponse response = new GameSaveHistorySeasonResponse();
        when(mapper.toResponse(season)).thenReturn(response);

        // Act
        PagedModel<GameSaveHistorySeasonResponse> result = assembler.toPagedModel(page);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getMetadata()).isNotNull()
                .satisfies(metadata -> {
                    assertThat(metadata.getSize()).isEqualTo(10);
                    assertThat(metadata.getNumber()).isEqualTo(1);
                    assertThat(metadata.getTotalElements()).isEqualTo(25);
                    assertThat(metadata.getTotalPages()).isEqualTo(3);
                });

        assertThat(result.getLinks())
                .hasSize(4)
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.NEXT.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.PREV.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.FIRST.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.LAST.value()));

        verify(mapper).toResponse(season);
    }

    @Test
    void toPagedModel_firstPage_doesNotIncludePrevLink() {
        // Arrange
        GameSaveHistorySeason season = createGameSaveHistorySeason();
        Page<GameSaveHistorySeason> page = new PageImpl<>(
                List.of(season),
                PageRequest.of(0, 10),
                25
        );

        GameSaveHistorySeasonResponse response = new GameSaveHistorySeasonResponse();
        when(mapper.toResponse(season)).thenReturn(response);

        // Act
        PagedModel<GameSaveHistorySeasonResponse> result = assembler.toPagedModel(page);

        // Assert
        assertThat(result.getLinks())
                .hasSize(3)
                .noneMatch(link -> link.getRel().value().equals(IanaLinkRelations.PREV.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.NEXT.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.FIRST.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.LAST.value()));
    }

    @Test
    void toPagedModel_lastPage_doesNotIncludeNextLink() {
        // Arrange
        GameSaveHistorySeason season = createGameSaveHistorySeason();
        Page<GameSaveHistorySeason> page = new PageImpl<>(
                List.of(season),
                PageRequest.of(2, 10),
                25
        );

        GameSaveHistorySeasonResponse response = new GameSaveHistorySeasonResponse();
        when(mapper.toResponse(season)).thenReturn(response);

        // Act
        PagedModel<GameSaveHistorySeasonResponse> result = assembler.toPagedModel(page);

        // Assert
        assertThat(result.getLinks())
                .hasSize(3)
                .noneMatch(link -> link.getRel().value().equals(IanaLinkRelations.NEXT.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.PREV.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.FIRST.value()))
                .anySatisfy(link -> assertThat(link.getRel().value()).isEqualTo(IanaLinkRelations.LAST.value()));
    }

    private GameSaveHistorySeason createGameSaveHistorySeason() {
        GameSaveRankingSeason rankingSeason = RankingTestFactory.createGameSaveRankingSeason();
        GameSaveAward award = AwardTestFactory.createGameSaveAward();
        GameSaveMedal medal = MedalTestFactory.createGameSaveMedal();

        return new GameSaveHistorySeason(
                rankingSeason,
                List.of(award),
                List.of(medal),
                null,
                null
        );
    }
}