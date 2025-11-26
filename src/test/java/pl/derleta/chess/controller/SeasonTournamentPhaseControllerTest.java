package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SeasonTournamentPhaseAssembler;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.season.SeasonTournamentPhaseResponse;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonTournamentPhaseControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private SeasonTournamentPhaseProvider provider;

    @Mock
    private SeasonTournamentPhaseAssembler assembler;

    @InjectMocks
    private SeasonTournamentPhaseController controller;

    @Test
    void findByTournamentId_invalidToken_shouldReturnForbidden() {
        // Arrange
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.findByTournamentId("invalid", UUID.randomUUID());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verify(tokenProvider).isValid("invalid");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByTournamentId_nullSeasonId_shouldReturnNotFoundWithErrorResponse() {
        // Arrange
        when(tokenProvider.isValid("token")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.findByTournamentId("token", null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid("token");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByTournamentId_validTokenAndSeasonId_shouldReturnOkWithResponse() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(tokenProvider.isValid("token")).thenReturn(true);
        List<SeasonTournamentPhase> phases = Collections.emptyList();
        CollectionModel<SeasonTournamentPhaseResponse> model = CollectionModel.empty();
        when(provider.findByTournamentId(seasonId)).thenReturn(phases);
        when(assembler.toModel(phases)).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.findByTournamentId("token", seasonId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(model);
        verify(tokenProvider).isValid("token");
        verify(provider).findByTournamentId(seasonId);
        verify(assembler).toModel(phases);
    }

}