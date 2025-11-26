package pl.derleta.chess.controller.assembler;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.GameSaveController;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.response.game.save.GameSaveResponse;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class GameSaveAssemblerTest {

    @Mock
    private GameSaveMapper mapper;

    @InjectMocks
    private GameSaveAssembler assembler;

    @Test
    void toModel_correctData_shouldAddSelfLinkToResponse() {
        // Arrange
        UUID saveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave domainObject = new GameSave(
                saveId,
                "Test Save",
                gameSavePlayerId,
                1L,
                null,
                new Date(123L),
                2025,
                7,
                null,
                0.20f,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        GameSaveResponse mappedResponse = GameSaveResponse.builder()
                .id(saveId)
                .name("Test Save")
                .build();

        when(mapper.toResponse(domainObject)).thenReturn(mappedResponse);

        Link expectedLink = linkTo(GameSaveController.class)
                .slash(saveId)
                .withSelfRel();

        // Act
        GameSaveResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getLinks())
                .isNotEmpty()
                .hasSize(1)
                .contains(expectedLink);
        verify(mapper).toResponse(domainObject);
    }

    @Test
    void toModel_validData_shouldPreserveResponseData() {
        // Arrange
        UUID saveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        String saveName = "Test Save";
        Long playerId = 1L;
        Date currentDate = new Date(123L);
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        GameSave domainObject = new GameSave(
                saveId,
                saveName,
                gameSavePlayerId,
                playerId,
                null,
                currentDate,
                2025,
                7,
                null,
                0.20f,
                timestamp,
                timestamp
        );

        GameSaveResponse mappedResponse = GameSaveResponse.builder()
                .id(saveId)
                .name(saveName)
                .playerId(playerId)
                .currentGameDate(currentDate)
                .achievementProgress(0.20f)
                .currentGameYear(2025)
                .currentGameMonth(7)
                .build();

        when(mapper.toResponse(domainObject)).thenReturn(mappedResponse);

        // Act
        GameSaveResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getId()).isEqualTo(saveId);
        assertThat(result.getName()).isEqualTo(saveName);
        assertThat(result.getPlayerId()).isEqualTo(playerId);
        assertThat(result.getCurrentGameDate()).isEqualTo(currentDate);
        assertThat(result.getAchievementProgress()).isEqualTo(0.20f);
        assertThat(result.getCurrentGameYear()).isEqualTo(2025);
        assertThat(result.getCurrentGameMonth()).isEqualTo(7);
        verify(mapper).toResponse(domainObject);
    }

}
