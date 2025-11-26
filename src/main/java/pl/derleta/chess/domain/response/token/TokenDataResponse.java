package pl.derleta.chess.domain.response.token;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.response.Response;
import pl.derleta.chess.domain.token.Role;

import java.util.Set;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class TokenDataResponse extends RepresentationModel<TokenDataResponse> implements Response {

    boolean valid;
    long userId;
    String email;
    String token;
    Set<Role> roles;

}
