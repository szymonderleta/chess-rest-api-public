package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.PagedModel;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.mapper.game.GameMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameAssemblerTest {

    @Mock
    private Page<Game> page;

    @Mock
    private PagedResourcesAssembler<Game> pagedResourcesAssembler;

    @Mock
    private PagedModel<GameResponse> pagedModel;


    @Mock
    private GameMapper mapper;

    @InjectMocks
    private GameAssembler assembler;

    @Test
    void toModel_returnsGameResponseWithSelfLink_whenMapperReturnsResponse() {
        UUID id = UUID.randomUUID();
        Game game = mock(Game.class);
        GameResponse response = GameResponse.builder().id(id).build();

        when(mapper.toResponse(game)).thenReturn(response);

        GameResponse result = assembler.toModel(game);

        assertNotNull(result.getLinks());
        assertTrue(result.getLinks().stream().anyMatch(link -> "self".equals(link.getRel().value())));
        assertEquals(id, result.getId());
    }

    @Test
    void toPagedModel_delegatesToPagedResourcesAssembler() {
        when(pagedResourcesAssembler.toModel(page, assembler)).thenReturn(pagedModel);

        PagedModel<GameResponse> result = assembler.toPagedModel(page, pagedResourcesAssembler);

        assertSame(pagedModel, result);
        verify(pagedResourcesAssembler).toModel(page, assembler);
    }

    @Test
    void toModel_nullList_returnsEmptyList() {
        // Act
        List<GameResponse> result = assembler.toModel((List<Game>) null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void toModel_emptyList_returnsEmptyList() {
        // Act
        List<GameResponse> result = assembler.toModel(List.of());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void toModel_singleElementList_returnsMappedList() {
        // Arrange
        Game game = mock(Game.class);
        GameResponse response = GameResponse.builder().id(UUID.randomUUID()).build();
        when(mapper.toResponse(game)).thenReturn(response);

        // Act
        List<GameResponse> result = assembler.toModel(List.of(game));

        // Assert
        assertEquals(1, result.size());
        assertEquals(response.getId(), result.getFirst().getId());
    }

    @Test
    void toModel_multipleElements_returnsMappedList() {
        // Arrange
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        GameResponse response1 = GameResponse.builder().id(UUID.randomUUID()).build();
        GameResponse response2 = GameResponse.builder().id(UUID.randomUUID()).build();
        when(mapper.toResponse(game1)).thenReturn(response1);
        when(mapper.toResponse(game2)).thenReturn(response2);

        // Act
        List<GameResponse> result = assembler.toModel(List.of(game1, game2));

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(r -> r.getId().equals(response1.getId())));
        assertTrue(result.stream().anyMatch(r -> r.getId().equals(response2.getId())));
    }

}
