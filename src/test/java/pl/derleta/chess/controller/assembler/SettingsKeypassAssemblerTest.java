package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SettingsKeypassController;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SettingsKeypassAssemblerTest {

    @Mock
    private SettingsKeypassMapper mapper;

    @InjectMocks
    private SettingsKeypassAssembler assembler;

    @Test
    void toModel_validDomainObject_shouldAddSelfLink() {
        // Arrange
        SettingsKeypass domainObject = mock(SettingsKeypass.class);
        SettingsKeypassResponse response = new SettingsKeypassResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        SettingsKeypassResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getLinks())
                .anyMatch(link -> link.getRel().equals(Link.of(linkTo(SettingsKeypassController.class).withSelfRel().getHref()).getRel()));
    }

    @Test
    void toModel_listOfDomainObjects_shouldReturnCollectionModelWithResponses() {
        // Arrange
        SettingsKeypass domainObject1 = mock(SettingsKeypass.class);
        SettingsKeypass domainObject2 = mock(SettingsKeypass.class);
        SettingsKeypassResponse response1 = new SettingsKeypassResponse();
        SettingsKeypassResponse response2 = new SettingsKeypassResponse();

        when(mapper.toResponse(domainObject1)).thenReturn(response1);
        when(mapper.toResponse(domainObject2)).thenReturn(response2);

        List<SettingsKeypass> domainObjects = List.of(domainObject1, domainObject2);

        // Act
        CollectionModel<SettingsKeypassResponse> result = assembler.toModel(domainObjects);

        // Assert
        assertThat(result.getContent()).containsExactly(response1, response2);
    }

}
