package pl.derleta.chess.mapper.token;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.response.token.TokenDataResponse;
import pl.derleta.chess.domain.token.Role;
import pl.derleta.chess.domain.token.TokenData;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TokenDataMapperTest {

    private final TokenDataMapper tokenDataMapper = new TokenDataMapperImpl();

    @Test
    void toResponse_validTokenData_returnsTokenDataResponse() {
        // Arrange
        Set<Role> roles = new HashSet<>();
        roles.add(new Role(1, "USER"));
        roles.add(new Role(2, "ADMIN"));

        TokenData tokenData = new TokenData(
                true,
                1000L,
                "test@example.com",
                "valid-token-string",
                roles
        );

        // Act
        TokenDataResponse result = tokenDataMapper.toResponse(tokenData);

        // Assert
        assertNotNull(result);
        assertTrue(result.isValid());
        assertEquals(1000L, result.getUserId());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("valid-token-string", result.getToken());
        assertEquals(roles, result.getRoles());
    }

}
