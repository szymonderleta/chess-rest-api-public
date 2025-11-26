package pl.derleta.chess.service.view;

import pl.derleta.chess.domain.model.view.VNationalityCount;

import java.util.List;
import java.util.UUID;

public interface VNationalityCountProvider {

    List<VNationalityCount> countForGameSaveId(UUID gameSaveId);

}
