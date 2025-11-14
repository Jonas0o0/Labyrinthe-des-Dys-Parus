package fr.univlille.iut.s302.dysparus.network;

public interface Network {
    public void onMessageRecu(String msg);
    public void envoyer(String msg);
    public void stop();
}
