package pl.derleta.chess.domain.request.game.save;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.model.reference.Gender;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.request.Request;

import java.sql.Date;

@Getter
@Builder
@ToString
public final class UserDataRequest implements Request {

    private long id;
    private String login;
    private String email;
    private String firstName;
    private String lastName;
    private int age;
    private Date birthDate;
    private Gender gender;
    private Nationality nationality;

}
