package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.model.board.Board;
import software.ulpgc.chess.architecture.model.board.Side;

public record Position(Board board, State state) {
    public static Position initial() {
        return new Position(Board.initial(), State.initial());
    }

    public Position next(Move move) {
        return new Position(this.board().next(move.from(), move.to()),
                this.state().next(CastlingRightUpdate.revokedBy(move, this.board.pieceAt(move.from())),
                        EnPassantUpdate.fetchTargetSquare(move, this.board.pieceAt(move.from()))));
    }

    public boolean canCastleKingSide() {
        return state.castlingRights().contains(
                state.side() == Side.WHITE ? CastlingRight.WHITE_KING_SIDE : CastlingRight.BLACK_KING_SIDE);
    }

    public boolean canCastleQueenSide() {
        return state.castlingRights().contains(
                state.side() == Side.WHITE ? CastlingRight.WHITE_QUEEN_SIDE : CastlingRight.BLACK_QUEEN_SIDE);
    }
}
