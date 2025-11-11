package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.ui.javafx.View;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractModele<T extends Modele> implements Modele {
    private final List<View<T>> observers = new ArrayList<>();

    public void addAboObserver(View<T> view) {
        observers.add(view);
    }

    public void removeAboObserver(View<T> view) {
        observers.remove(view);
    }

    public void notifyAbobserver() {
        for (View<T> v : new ArrayList<>(observers)) {
            v.update(getThis()); // on passe le modèle concret
        }
    }

    protected abstract T getThis();
}

