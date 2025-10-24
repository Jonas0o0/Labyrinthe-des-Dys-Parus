package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Stage;

import java.util.ArrayList;

public class ProgressionPane implements View {

    private Game game;

    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void update(Game game) {
        this.game = game;
        ArrayList<Stage> stages = game.getStage();


    }
}
