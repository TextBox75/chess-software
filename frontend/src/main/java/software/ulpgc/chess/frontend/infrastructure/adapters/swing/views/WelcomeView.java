package software.ulpgc.chess.frontend.infrastructure.adapters.swing.views;

import software.ulpgc.chess.frontend.architecture.model.Position;
import software.ulpgc.chess.frontend.architecture.usecase.UseCases;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.Navigator;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.View;
import software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.*;

import javax.swing.JComponent;
import java.util.Optional;

import static software.ulpgc.chess.frontend.infrastructure.adapters.swing.components.TableLayout.SIDE_WIDTH;

public class WelcomeView implements View {
    private final JComponent component;

    public WelcomeView(UseCases useCases, Navigator navigator) {
        Column side = new Column(18)
                .with(Labels.wrapped("Juega al ajedrez con quien tenga tu código", Theme.HERO, Theme.INK, SIDE_WIDTH))
                .with(Labels.wrapped("Crea una sala, pasa sus cuatro letras a la otra persona y empezad la partida.",
                        Theme.BODY, Theme.INK, SIDE_WIDTH))
                .with(new TextForm<>("Tu nombre", "Entrar", SIDE_WIDTH,
                        name -> useCases.registerPlayer().execute(name), navigator::enterAs).component())
                .alignedTop();
        BoardPanel board = new BoardPanel(BoardPanel.State.still(Position.initial(), Optional.empty()));
        component = TableLayout.of(board.component(), side.component());
    }

    @Override
    public JComponent component() {
        return component;
    }
}
