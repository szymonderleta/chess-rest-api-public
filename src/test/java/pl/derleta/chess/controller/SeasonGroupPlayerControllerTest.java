package pl.derleta.chess.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.SeasonGroupPlayerAssembler;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.response.ErrorResponse;
import pl.derleta.chess.domain.response.season.SeasonGroupPlayerResponse;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.token.TokenProvider;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonGroupPlayerControllerTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private SeasonGroupPlayerProvider provider;

    @Mock
    private SeasonGroupPlayerAssembler assembler;

    @InjectMocks
    private SeasonGroupPlayerController controller;

    @Test
    void findByGroupId_invalidToken_shouldReturnForbidden() {
        // Arrange
        when(tokenProvider.isValid("invalid")).thenReturn(false);

        // Act
        ResponseEntity<?> response = controller.findByGroupId("invalid", UUID.randomUUID());

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verify(tokenProvider).isValid("invalid");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGroupId_nullSeasonId_shouldReturnNotFoundWithErrorResponse() {
        // Arrange
        when(tokenProvider.isValid("token")).thenReturn(true);

        // Act
        ResponseEntity<?> response = controller.findByGroupId("token", null);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isInstanceOf(ErrorResponse.class);
        verify(tokenProvider).isValid("token");
        verifyNoInteractions(provider, assembler);
    }

    @Test
    void findByGroupId_validTokenAndSeasonId_shouldReturnOkWithResponse() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        when(tokenProvider.isValid("token")).thenReturn(true);
        List<SeasonGroupPlayer> players = Collections.emptyList();
        CollectionModel<SeasonGroupPlayerResponse> model = CollectionModel.empty();
        when(provider.findByGroupId(seasonId)).thenReturn(players);
        when(assembler.toModel(players)).thenReturn(model);

        // Act
        ResponseEntity<?> response = controller.findByGroupId("token", seasonId);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(model);
        verify(tokenProvider).isValid("token");
        verify(provider).findByGroupId(seasonId);
        verify(assembler).toModel(players);
    }

}