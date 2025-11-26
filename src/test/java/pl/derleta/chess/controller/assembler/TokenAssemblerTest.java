package pl.derleta.chess.controller.assembler;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.TokenController;
import pl.derleta.chess.domain.response.token.TokenDataResponse;
import pl.derleta.chess.domain.token.TokenData;
import pl.derleta.chess.mapper.token.TokenDataMapper;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class TokenAssemblerTest {

    @Mock
    private TokenDataMapper tokenDataMapper;

    @InjectMocks
    private TokenAssembler assembler;

    @Test
    void toModel_validTokenData_addsSelfLinkToResponse() {
        // Arrange
        TokenData domainObject = new TokenData(true, 123L, "tester@example.com", "token-value", Set.of());
        TokenDataResponse mappedResponse = TokenDataResponse.builder()
                .valid(domainObject.isValid())
                .userId(domainObject.getUserId())
                .email(domainObject.getEmail())
                .token(domainObject.getToken())
                .roles(domainObject.getRoles())
                .build();

        when(tokenDataMapper.toResponse(domainObject)).thenReturn(mappedResponse);

        Link expectedLink = linkTo(TokenController.class)
                .withSelfRel();

        // Act
        TokenDataResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.isValid()).isEqualTo(domainObject.isValid());
        assertThat(result.getUserId()).isEqualTo(domainObject.getUserId());
        assertThat(result.getToken()).isEqualTo(domainObject.getToken());
        assertThat(result.getLinks()).containsExactly(expectedLink);

        verify(tokenDataMapper).toResponse(domainObject);
    }

    @Test
    void toModel_validTokenData_mapsFieldsCorrectly() {
        // Arrange
        TokenData domainObject = new TokenData(true, 123L, "tester@example.com", "token-value", Set.of());
        TokenDataResponse mappedResponse = TokenDataResponse.builder()
                .valid(domainObject.isValid())
                .userId(domainObject.getUserId())
                .email(domainObject.getEmail())
                .token(domainObject.getToken())
                .roles(domainObject.getRoles())
                .build();

        when(tokenDataMapper.toResponse(domainObject)).thenReturn(mappedResponse);

        // Act
        TokenDataResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.isValid()).isEqualTo(domainObject.isValid());
        assertThat(result.getUserId()).isEqualTo(domainObject.getUserId());
        assertThat(result.getEmail()).isEqualTo(domainObject.getEmail());
        assertThat(result.getToken()).isEqualTo(domainObject.getToken());
        assertThat(result.getRoles().size()).isEqualTo(domainObject.getRoles().size());

        verify(tokenDataMapper).toResponse(domainObject);
    }

}
