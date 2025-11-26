package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.BoardThemeEntity;
import pl.derleta.chess.domain.model.reference.BoardTheme;

public class BoardThemeTestFactory {

    public static BoardThemeEntity createBoardThemeEntity() {
        BoardThemeEntity entity = new BoardThemeEntity();
        entity.setId(1);
        entity.setName("Classic");
        entity.setWhiteField("#FFFFFF");
        entity.setWhiteFieldSelected("#F0F0F0");
        entity.setWhiteFieldPossible("#E0E0E0");
        entity.setWhiteFieldLastMove("#D0D0D0");
        entity.setWhiteFieldBestMove("#C0C0C0");
        entity.setBlackField("#000000");
        entity.setBlackFieldSelected("#101010");
        entity.setBlackFieldPossible("#202020");
        entity.setBlackFieldLastMove("#303030");
        entity.setBlackFieldBestMove("#404040");
        entity.setBorderColor("#505050");
        entity.setIconsCatalog("default");
        return entity;
    }

    public static BoardTheme createBoardTheme() {
        return new BoardTheme(
                1,
                "Classic",
                "#FFFFFF",
                "#F0F0F0",
                "#E0E0E0",
                "#D0D0D0",
                "#C0C0C0",
                "#000000",
                "#101010",
                "#202020",
                "#303030",
                "#404040",
                "#505050",
                "default"
        );
    }

}