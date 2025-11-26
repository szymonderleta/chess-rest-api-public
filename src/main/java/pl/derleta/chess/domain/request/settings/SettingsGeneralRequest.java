package pl.derleta.chess.domain.request.settings;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import pl.derleta.chess.domain.model.reference.Difficulty;
import pl.derleta.chess.domain.request.Request;

@Getter
@Builder
@ToString
public final class SettingsGeneralRequest implements Request {

    private Boolean autoPromotionQueen;
    private Difficulty difficulty;
    private Boolean bonusContent;

}
