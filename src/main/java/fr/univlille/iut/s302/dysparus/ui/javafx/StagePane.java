package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;
import fr.univlille.iut.s302.dysparus.domain.Maze;
import fr.univlille.iut.s302.dysparus.domain.Stage;

import java.util.ArrayList;

public class StagePane implements View{

    private Game game;

    public void setGame(Game game) {
        this.game = game;
        this.game.addAboObserver(this);
        this.update(this.game);
    }

    public void update(Game game) {


    }
}
