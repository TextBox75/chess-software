package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.MoveValidator;
import software.ulpgc.chess.architecture.model.board.Side;
import software.ulpgc.chess.architecture.model.board.Square;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static software.ulpgc.chess.architecture.model.game.GameStatus.*;

public record Game(
        Position position,
        GameStatus status,
        ChessClock clock,
        List<Move> moveHistory
) {

    public static Game initial() {
        return new Game(
                Position.initial(),
                GameStatus.PLAYING,
                ChessClock.initial(),
                new ArrayList<>()
        );
    }

    public Game play(Square from, Square to) {

        Move move = new Move(from, to);

        Position nextPosition = this.position;
        if (new MoveValidator(this.position).isLegal(move)) {
            nextPosition = new Position(this.position.board().next(from, to), this.position.state());
        }

        if (nextPosition.board().equals(this.position.board()) || this.status == CHECKMATE) return this;

        return new Game(
                nextPosition,
                checkGameStatus(nextPosition),
                ChessClock.initial(),
                Stream.concat(this.moveHistory.stream(), Stream.of(move)).toList()
        );
    }

    private GameStatus checkGameStatus(Position position) {
        Side oppositeSide = this.position.state().side().opposite();
        boolean inCheck = position.isInCheck();

        if (inCheck) {
            //if (new MoveValidator(position).) return CHECKMATE;
            return CHECK;
        }

        return PLAYING;
    }
}
