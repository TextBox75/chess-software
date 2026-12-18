package software.ulpgc.chess.architecture.model.game;

import software.ulpgc.chess.architecture.domain.AttackDetector;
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
        List<Move> moveHistory
) {

    public static Game initial() {
        return new Game(
                Position.initial(),
                GameStatus.PLAYING,
                new ArrayList<>()
        );
    }

    public Game play(Square from, Square to) {

        Move move = new Move(from, to);

        Position nextPosition = this.position;
        if (new MoveValidator(this.position).isLegal(move)) {
            nextPosition = this.position.next(move);
        }

        return new Game(
                nextPosition,
                checkGameStatus(nextPosition),
                Stream.concat(this.moveHistory.stream(), Stream.of(move)).toList()
        );
    }

    private GameStatus checkGameStatus(Position position) {
        boolean inCheck = new AttackDetector(position).isInCheck(position.state().side());

        if (inCheck) {
            return CHECK;
        }

        return PLAYING;
    }
}
