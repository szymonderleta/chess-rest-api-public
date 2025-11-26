package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SeasonTournamentPhaseController;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.season.SeasonTournamentPhaseResponse;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SeasonTournamentPhaseAssemblerTest {

    @Mock
    private SeasonTournamentPhaseMapper mapper;

    @InjectMocks
    private SeasonTournamentPhaseAssembler assembler;

    @Test
    void toModel_correctData_shouldAddSelfLink() {
        // Arrange
        SeasonTournamentPhase domain = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhaseResponse response = new SeasonTournamentPhaseResponse();
        when(mapper.toResponse(domain)).thenReturn(response);

        Link expectedLink = linkTo(SeasonTournamentPhaseController.class).withSelfRel();

        // Act
        SeasonTournamentPhaseResponse result = assembler.toModel(domain);

        // Assert
        assertThat(result.getLinks()).contains(expectedLink);
        verify(mapper).toResponse(domain);
    }

    @Test
    void toModel_listOfDomainObjects_returnsCollectionModel() {
        // Arrange
        SeasonTournamentPhase domain1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase domain2 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhaseResponse response1 = new SeasonTournamentPhaseResponse();
        SeasonTournamentPhaseResponse response2 = new SeasonTournamentPhaseResponse();
        when(mapper.toResponse(domain1)).thenReturn(response1);
        when(mapper.toResponse(domain2)).thenReturn(response2);

        // Act
        CollectionModel<SeasonTournamentPhaseResponse> result = assembler.toModel(List.of(domain1, domain2));

        // Assert
        assertThat(result.getContent()).containsExactly(response1, response2);
    }

}
