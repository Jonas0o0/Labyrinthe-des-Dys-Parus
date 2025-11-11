package fr.univlille.iut.s302.dysparus.ui.javafx;

import fr.univlille.iut.s302.dysparus.domain.Modele;

public interface View<T extends Modele> {
    void update(T game);
    void set(T game);
}
