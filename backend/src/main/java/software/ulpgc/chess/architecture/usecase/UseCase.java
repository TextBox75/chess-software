package software.ulpgc.chess.architecture.usecase;

public interface UseCase<O, I> {
    O execute(I input);
}