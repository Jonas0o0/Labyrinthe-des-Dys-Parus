package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Game;

public interface View{
    public void update(Game model);
    public void setGame(Game game);
}