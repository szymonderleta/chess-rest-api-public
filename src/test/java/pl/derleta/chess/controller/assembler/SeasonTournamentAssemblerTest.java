package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SeasonTournamentController;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.response.season.SeasonTournamentResponse;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SeasonTournamentAssemblerTest {

    @Mock
    private SeasonTournamentMapper mapper;

    @InjectMocks
    private SeasonTournamentAssembler assembler;

    @Test
    void toModel_correctData_shouldAddSelfLink() {
        // Arrange
        SeasonTournament domain = mock(SeasonTournament.class);
        SeasonTournamentResponse response = new SeasonTournamentResponse();
        when(mapper.toResponse(domain)).thenReturn(response);

        Link expectedLink = linkTo(SeasonTournamentController.class).withSelfRel();

        // Act
        SeasonTournamentResponse result = assembler.toModel(domain);

        // Assert
        assertThat(result.getLinks()).contains(expectedLink);
        verify(mapper).toResponse(domain);
    }

    @Test
    void toModel_listOfDomainObjects_returnsCollectionModel() {
        // Arrange
        SeasonTournament domain1 = mock(SeasonTournament.class);
        SeasonTournament domain2 = mock(SeasonTournament.class);
        SeasonTournamentResponse response1 = new SeasonTournamentResponse();
        SeasonTournamentResponse response2 = new SeasonTournamentResponse();
        when(mapper.toResponse(domain1)).thenReturn(response1);
        when(mapper.toResponse(domain2)).thenReturn(response2);

        // Act
        CollectionModel<SeasonTournamentResponse> result = assembler.toModel(List.of(domain1, domain2));

        // Assert
        assertThat(result.getContent()).containsExactly(response1, response2);
    }

}
