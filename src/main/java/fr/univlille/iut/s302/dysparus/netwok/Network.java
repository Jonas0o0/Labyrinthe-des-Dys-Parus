package fr.univlille.iut.s302.dysparus.netwok;

public interface Network {
    static void onMessageRecu(String msg) {}
    static void envoyer(String msg) {}
    public static void stop() {}
}
