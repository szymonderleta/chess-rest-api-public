package pl.derleta.chess.domain.response.view;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.response.Response;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class VAchievementProgressResponse extends RepresentationModel<VAchievementProgressResponse> implements Response {

    private UUID gameSaveId;
    private Integer totalPoints;
    private Integer totalAchievements;
    private BigDecimal calculatedProgress;

}
