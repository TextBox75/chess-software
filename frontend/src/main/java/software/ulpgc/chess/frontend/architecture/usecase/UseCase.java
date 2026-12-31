package software.ulpgc.chess.frontend.architecture.usecase;

public interface UseCase<O, I> {
    O execute(I input);
}
