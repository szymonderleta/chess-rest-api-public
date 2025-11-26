package pl.derleta.chess.domain.response.reference;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.response.Response;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class AchievementTypeResponse extends RepresentationModel<AchievementTypeResponse> implements Response {

    Integer id;
    String name;
    String description;

}
