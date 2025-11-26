package pl.derleta.chess.controller.assembler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.response.profile.PlayerProfileDataResponse;
import pl.derleta.chess.mapper.profile.PlayerProfileDataMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerProfileDataAssemblerTest {

    @Mock
    private PlayerProfileDataMapper mapper;

    @InjectMocks
    private PlayerProfileDataAssembler assembler;

    @Test
    void toModel_returnsGameResponseWithSelfLink_whenMapperReturnsResponse() {
        PlayerProfileData game = mock(PlayerProfileData.class);
        PlayerProfileDataResponse response = PlayerProfileDataResponse.builder().build();

        when(mapper.toResponse(game)).thenReturn(response);

        PlayerProfileDataResponse result = assembler.toModel(game);

        assertNotNull(result.getLinks());
        assertTrue(result.getLinks().stream().anyMatch(link -> "self".equals(link.getRel().value())));
    }

}