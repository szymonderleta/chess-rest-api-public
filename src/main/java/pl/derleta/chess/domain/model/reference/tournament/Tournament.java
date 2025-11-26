package pl.derleta.chess.domain.model.reference.tournament;

import pl.derleta.chess.domain.model.ModelData;

public record Tournament(
        Integer id,
        String name,
        String description,
        TournamentType type,
        TournamentGroup group,
        Integer intervalYears,
        Integer firstSeason
) implements ModelData {
}
