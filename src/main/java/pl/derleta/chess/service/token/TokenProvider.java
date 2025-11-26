package pl.derleta.chess.service.token;

import pl.derleta.chess.domain.token.Role;
import pl.derleta.chess.domain.token.TokenData;

import java.util.Set;


public interface TokenProvider {

    TokenData getTokenData(String token);

    boolean isValid(String token);

    boolean isValid(String authorizationHeader, long userId);

    Long getUserId(String token);

    String getEmail(String token);

    Set<Role> getRoles(String token);

}
