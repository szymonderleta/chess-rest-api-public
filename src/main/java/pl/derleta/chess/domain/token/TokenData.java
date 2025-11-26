package pl.derleta.chess.domain.token;

import lombok.*;

import java.util.Set;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@Builder
public class TokenData {

    boolean valid;
    long userId;
    String email;
    String token;
    Set<Role> roles;

}
