package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.dbenum.PieceTypeEntity;

import java.math.BigDecimal;

public class PieceTypeTestFactory {

    public static PieceTypeEntity createPieceTypeEntity() {
        Byte id = 1;

        PieceTypeEntity entity = new PieceTypeEntity();
        entity.setId(id);
        entity.setCode('P');
        entity.setName("Pawn");
        entity.setValue(new BigDecimal("1.0"));
        entity.setSortOrder((byte) 10);

        return entity;
    }

}
