package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SeasonTournamentAssembler;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.season.SeasonTournamentResponse;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonTournamentControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private SeasonTournamentProvider provider;

    @Mock
    private SeasonTournamentAssembler assembler;

    @InjectMocks
    private SeasonTournamentController controller;

    @Test
    void findBySeasonId_invalidToken_shouldReturnForbidden() {
        // Arrange
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.findBySeasonId("invalid", UUID.randomUUID());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verify(tokenProvider).isValid("invalid");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findBySeasonId_nullSeasonId_shouldReturnNotFoundWithErrorResponse() {
        // Arrange
        when(tokenProvider.isValid("token")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.findBySeasonId("token", null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid("token");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findBySeasonId_validTokenAndSeasonId_shouldReturnOkWithResponse() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(tokenProvider.isValid("token")).thenReturn(true);
        List<SeasonTournament> tournaments = Collections.emptyList();
        CollectionModel<SeasonTournamentResponse> model = CollectionModel.empty();
        when(provider.findBySeasonId(seasonId)).thenReturn(tournaments);
        when(assembler.toModel(tournaments)).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.findBySeasonId("token", seasonId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(model);
        verify(tokenProvider).isValid("token");
        verify(provider).findBySeasonId(seasonId);
        verify(assembler).toModel(tournaments);
    }

}