package software.ulpgc.chess.architecture.model.game;

public record GameStatusContext(boolean inCheck, boolean hasLegalMoves) { }
