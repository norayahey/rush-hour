package hu.rushhour.io;

import hu.rushhour.logic.Level;

/** A game state loaded from XML: the position and the human player's name. */
public record SavedGame(Level level, String playerName) {
}
