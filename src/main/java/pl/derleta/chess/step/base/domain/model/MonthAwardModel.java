package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;

import java.util.List;


/**
 * Represents the monthly award model, which contains data about the season,
 * rankings, medals, and various game win collections for the best players.
 * This model is used to process and store information about monthly achievements.
 */
public record MonthAwardModel(
        GameSaveSeason season,
        List<GameSaveRankingSeason> seasonRankingList,
        // store best players score, and game save owner score, might store more than one player medals collection
        List<GameSaveMedal> medalList,
        // store best players score, and game save owner score, might store more than one player winning a black games collection
        List<Game> blackGameWinsList,
        // store best players score, and game save owner score, might store more than one player winning a checkmate games collection
        List<Game> checkmateGameWinsList,
        // store best players score, and game save owner score, might store more than one player winning a swiss games collection
        List<Game> swissGameWinsList
) implements ProcessModel {
}
