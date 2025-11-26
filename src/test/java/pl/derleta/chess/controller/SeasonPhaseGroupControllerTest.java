package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SeasonPhaseGroupAssembler;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.season.SeasonPhaseGroupResponse;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonPhaseGroupControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private SeasonPhaseGroupProvider provider;

    @Mock
    private SeasonPhaseGroupAssembler assembler;

    @InjectMocks
    private SeasonPhaseGroupController controller;

    @Test
    void findByPhaseId_invalidToken_shouldReturnForbidden() {
        // Arrange
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.findByPhaseId("invalid", UUID.randomUUID());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verify(tokenProvider).isValid("invalid");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByPhaseId_nullSeasonId_shouldReturnNotFoundWithErrorResponse() {
        // Arrange
        when(tokenProvider.isValid("token")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.findByPhaseId("token", null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid("token");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByPhaseId_validTokenAndSeasonId_shouldReturnOkWithResponse() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(tokenProvider.isValid("token")).thenReturn(true);
        List<SeasonPhaseGroup> groups = Collections.emptyList();
        CollectionModel<SeasonPhaseGroupResponse> model = CollectionModel.empty();
        when(provider.findByPhaseId(seasonId)).thenReturn(groups);
        when(assembler.toModel(groups)).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.findByPhaseId("token", seasonId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(model);
        verify(tokenProvider).isValid("token");
        verify(provider).findByPhaseId(seasonId);
        verify(assembler).toModel(groups);
    }

}