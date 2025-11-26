package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.SettingsController;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.response.settings.SettingsResponse;
import pl.derleta.chess.mapper.settings.SettingsMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class SettingsAssemblerTest {

    @Mock
    SettingsMapper mapper;

    @InjectMocks
    SettingsAssembler assembler;

    @Test
    void toModel_validDomainObject_returnsResponseWithSelfLink() {
        // Arrange
        Settings domainObject = mock(Settings.class);
        SettingsResponse response = new SettingsResponse();
        when(mapper.toResponse(domainObject)).thenReturn(response);

        // Act
        SettingsResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result).isSameAs(response);
        assertThat(result.getLinks())
                .anyMatch(link -> link.getRel().equals(Link.of(linkTo(SettingsController.class).withSelfRel().getHref()).getRel()));
    }

}
