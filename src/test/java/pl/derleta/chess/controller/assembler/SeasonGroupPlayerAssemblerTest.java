package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SeasonGroupPlayerController;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.response.season.SeasonGroupPlayerResponse;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SeasonGroupPlayerAssemblerTest {

    @Mock
    private SeasonGroupPlayerMapper mapper;

    @InjectMocks
    private SeasonGroupPlayerAssembler assembler;

    @Test
    void toModel_correctData_shouldAddSelfLink() {
        // Arrange
        SeasonGroupPlayer domain = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayerResponse response = new SeasonGroupPlayerResponse();
        when(mapper.toResponse(domain)).thenReturn(response);

        Link expectedLink = linkTo(SeasonGroupPlayerController.class).withSelfRel();

        // Act
        SeasonGroupPlayerResponse result = assembler.toModel(domain);

        // Assert
        assertThat(result.getLinks()).contains(expectedLink);
        verify(mapper).toResponse(domain);
    }

    @Test
    void toModel_listOfDomainObjects_returnsCollectionModel() {
        // Arrange
        SeasonGroupPlayer domain1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer domain2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayerResponse response1 = new SeasonGroupPlayerResponse();
        SeasonGroupPlayerResponse response2 = new SeasonGroupPlayerResponse();
        when(mapper.toResponse(domain1)).thenReturn(response1);
        when(mapper.toResponse(domain2)).thenReturn(response2);

        // Act
        CollectionModel<SeasonGroupPlayerResponse> result = assembler.toModel(List.of(domain1, domain2));

        // Assert
        assertThat(result.getContent()).containsExactly(response1, response2);
    }

}
