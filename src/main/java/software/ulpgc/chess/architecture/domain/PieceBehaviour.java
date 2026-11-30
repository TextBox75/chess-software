package software.ulpgc.chess.architecture.domain;

public enum PieceBehaviour implements PieceMovement, PieceAttack {

    KnightBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance distance = new SquareDistance(from, to);
            return (distance.absX() == 1 && distance.absY() == 2) ||
                    (distance.absX() == 2 && distance.absY() == 1);
        }

        @Override
        public boolean isAttackValid(Square from, Square to)  {
            return isMoveValid(from, to);
        }
    },

    BishopBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance distance = new SquareDistance(from, to);
            return distance.isDiagonal();
        }

        @Override
        public boolean isAttackValid(Square from, Square to)  {
            return isMoveValid(from, to);
        }
    },

    RookBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance distance = new SquareDistance(from, to);
            return distance.isOrthogonal();
        }

        @Override
        public boolean isAttackValid(Square from, Square to)  {
            return isMoveValid(from, to);
        }
    },

    QueenBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance distance = new SquareDistance(from, to);
            return distance.isOrthogonal() || distance.isDiagonal();
        }

        @Override
        public boolean isAttackValid(Square from, Square to)  {
            return isMoveValid(from, to);
        }
    },

    KingBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance distance = new SquareDistance(from, to);
            return Math.max(distance.absX(), distance.absY()) == 1;
        }

        @Override
        public boolean isAttackValid(Square from, Square to)  {
            return isMoveValid(from, to);
        }
    },

    WhitePawnBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance dist = new SquareDistance(from, to);
            return dist.isVertical() && dist.y() > 0 && dist.y() <= (from.rank() == Rank.R2 ? 2 : 1);
        }

        @Override
        public boolean isAttackValid(Square from, Square to) {
            SquareDistance dist = new SquareDistance(from, to);
            return dist.isDiagonal() && dist.y() == 1;
        }
    },

    BlackPawnBehaviour {
        @Override
        public boolean isMoveValid(Square from, Square to) {
            SquareDistance dist = new SquareDistance(from, to);
            return dist.isVertical() && dist.y() < 0 && dist.y() >= (from.rank() == Rank.R7 ? -2 : -1);
        }

        @Override
        public boolean isAttackValid(Square from, Square to) {
            SquareDistance dist = new SquareDistance(from, to);
            return dist.isDiagonal() && dist.y() == -1;
        }
    }
}