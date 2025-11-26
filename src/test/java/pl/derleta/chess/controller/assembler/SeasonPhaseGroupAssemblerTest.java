package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SeasonPhaseGroupController;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.response.season.SeasonPhaseGroupResponse;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SeasonPhaseGroupAssemblerTest {

    @Mock
    private SeasonPhaseGroupMapper mapper;

    @InjectMocks
    private SeasonPhaseGroupAssembler assembler;

    @Test
    void toModel_correctData_shouldAddSelfLink() {
        // Arrange
        SeasonPhaseGroup domain = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroupResponse response = new SeasonPhaseGroupResponse();
        when(mapper.toResponse(domain)).thenReturn(response);

        Link expectedLink = linkTo(SeasonPhaseGroupController.class).withSelfRel();

        // Act
        SeasonPhaseGroupResponse result = assembler.toModel(domain);

        // Assert
        assertThat(result.getLinks()).contains(expectedLink);
        verify(mapper).toResponse(domain);
    }

    @Test
    void toModel_listOfDomainObjects_returnsCollectionModel() {
        // Arrange
        SeasonPhaseGroup domain1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup domain2 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroupResponse response1 = new SeasonPhaseGroupResponse();
        SeasonPhaseGroupResponse response2 = new SeasonPhaseGroupResponse();
        when(mapper.toResponse(domain1)).thenReturn(response1);
        when(mapper.toResponse(domain2)).thenReturn(response2);

        // Act
        CollectionModel<SeasonPhaseGroupResponse> result = assembler.toModel(List.of(domain1, domain2));

        // Assert
        assertThat(result.getContent()).containsExactly(response1, response2);
    }

}
